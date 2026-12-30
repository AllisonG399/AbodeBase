package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.AdminLessonResponse;
import com.abodebase.api.content.dto.LessonCountsResponse;
import com.abodebase.api.content.dto.LessonRequest;
import com.abodebase.api.content.dto.PageResponse;
import com.abodebase.api.content.entity.ContentDocument;
import com.abodebase.api.content.entity.Lesson;
import com.abodebase.api.content.dto.LessonStatus;
import com.abodebase.api.content.entity.Topic;
import com.abodebase.api.content.repository.ContentDocumentRepository;
import com.abodebase.api.content.repository.LessonRepository;
import com.abodebase.api.content.repository.PublishedContentRepository;
import com.abodebase.api.content.repository.TopicRepository;

import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The admin's lesson rules: web addresses stay free and locked while published,
 * publishing needs an "In short" sentence and an area, and topics are reused
 * from the shared list (ADR-0015, ADR-0016).
 *
 * Every method that builds a response runs in a transaction, because topics
 * load lazily and the session closes when the service returns.
 */
@Service
public class LessonService {

    private static final Logger log = LoggerFactory.getLogger(LessonService.class);

    private static final String SLUG_TAKEN = "Another lesson already uses this web address.";

    // The unique key on lessons.slug (V3__). MySQL reports it as "lessons.uk_lessons_slug".
    private static final String SLUG_KEY = "uk_lessons_slug";

    private final LessonRepository lessonRepository;
    private final ContentDocumentRepository documentRepository;
    private final TopicRepository topicRepository;
    private final PublishedContentRepository publishedRepository;
    private final ImageCleanupService imageCleanup;

    public LessonService(
        LessonRepository lessonRepository,
        ContentDocumentRepository documentRepository,
        TopicRepository topicRepository,
        PublishedContentRepository publishedRepository,
        ImageCleanupService imageCleanup
    ) {
        this.lessonRepository = lessonRepository;
        this.documentRepository = documentRepository;
        this.topicRepository = topicRepository;
        this.publishedRepository = publishedRepository;
        this.imageCleanup = imageCleanup;
    }

    // ============================================
    // Read
    // ============================================

    // Newest change first, one page at a time.
    @Transactional(readOnly = true)
    public PageResponse<AdminLessonResponse> listLessons(
        int page,
        int size,
        LessonStatus status,
        String q
    ) {
        PageRequest request = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.DESC, "updatedAt")
        );

        return PageResponse.from(
            lessonRepository.findForAdmin(status, titlePattern(q), request),
            this::toResponse
        );
    }

    // How many lessons each status holds, whatever the search says.
    // "all" is the sum, so it always matches the three numbers beside it.
    @Transactional(readOnly = true)
    public LessonCountsResponse countLessons() {
        long draft = lessonRepository.countByStatus(LessonStatus.DRAFT);
        long published = lessonRepository.countByStatus(LessonStatus.PUBLISHED);
        long archived = lessonRepository.countByStatus(LessonStatus.ARCHIVED);

        return new LessonCountsResponse(draft + published + archived, draft, published, archived);
    }

    @Transactional(readOnly = true)
    public AdminLessonResponse getLesson(UUID id) {
        return toResponse(findLesson(id));
    }

    // ============================================
    // Create and Update
    // ============================================

    @Transactional
    public AdminLessonResponse createLesson(LessonRequest request) {
        if (lessonRepository.existsBySlug(request.getSlug())) {
            throw new BadRequestException(SLUG_TAKEN);
        }

        Lesson lesson = new Lesson();
        lesson.setDocument(documentRepository.save(new ContentDocument()));
        applyDetails(lesson, request);

        Lesson saved = saveCheckingSlug(lesson);
        log.info("Lesson {} created", saved.getId());

        return toResponse(saved);
    }

    @Transactional
    public AdminLessonResponse updateLesson(UUID id, LessonRequest request) {
        Lesson lesson = findLesson(id);
        boolean published = lesson.getStatus() == LessonStatus.PUBLISHED;

        // Published web addresses never change, so links to them keep working.
        if (published && !request.getSlug().equals(lesson.getSlug())) {
            throw new BadRequestException(
                "The web address can't change while the lesson is published. Unpublish it first."
            );
        }

        if (lessonRepository.existsBySlugAndIdNot(request.getSlug(), id)) {
            throw new BadRequestException(SLUG_TAKEN);
        }

        applyDetails(lesson, request);

        // A published lesson must keep what publishing needed.
        if (published) {
            checkReadyToPublish(lesson);
        }

        return toResponse(saveCheckingSlug(lesson));
    }

    // ============================================
    // Status
    // ============================================

    /**
     * Unpublishes, archives or restores a lesson. Publishing goes through
     * PublishService, which checks the content and writes the copy readers see.
     * Taking a lesson off the site deletes that copy, so nothing stale is kept;
     * publishing again builds a fresh one from the draft.
     */
    @Transactional
    public AdminLessonResponse changeStatus(UUID id, LessonStatus status) {
        Lesson lesson = findLesson(id);

        if (status == LessonStatus.PUBLISHED) {
            throw new BadRequestException("Use Publish to publish a lesson.");
        }

        // Off the site: the copy goes. Its images stay while the draft uses
        // them, so the lesson can be published again.
        publishedRepository.findById(lesson.getDocument().getId()).ifPresent(copy -> {
            Set<UUID> released = new HashSet<>();
            copy.getImages().forEach(image -> released.add(image.getId()));
            publishedRepository.delete(copy);
            imageCleanup.release(released);
        });

        lesson.setStatus(status);
        log.info("Lesson {} status changed to {}", id, status);

        return toResponse(lessonRepository.saveAndFlush(lesson));
    }

    // ============================================
    // Helpers
    // ============================================

    private Lesson findLesson(UUID id) {
        return lessonRepository.findById(id)
            .orElseThrow(() -> new BadRequestException("Lesson not found."));
    }

    /**
     * Saves now rather than at the end of the transaction, so the database's
     * answer arrives here. existsBySlug runs first, but two saves at the same
     * moment can both pass it; the unique key then refuses the second, which
     * gets the same message instead of a 500. Any other refusal is a real fault
     * and still goes to the catch-all handler. saveAndFlush also runs
     * @PreUpdate now, so the response shows the new updatedAt.
     */
    private Lesson saveCheckingSlug(Lesson lesson) {
        try {
            return lessonRepository.saveAndFlush(lesson);
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException violation
                && violation.getConstraintName() != null
                && violation.getConstraintName().endsWith(SLUG_KEY)) {
                throw new BadRequestException(SLUG_TAKEN);
            }
            throw exception;
        }
    }

    private void applyDetails(Lesson lesson, LessonRequest request) {
        lesson.setTitle(request.getTitle().trim());
        lesson.setSlug(request.getSlug());
        lesson.setSummary(blankToNull(request.getSummary()));
        lesson.setArea(request.getArea());
        lesson.setTopics(findOrCreateTopics(request.getTopics()));
    }

    // Publishing needs the "In short" sentence and an area (the admin form's checklist).
    private void checkReadyToPublish(Lesson lesson) {
        List<String> missing = new ArrayList<>();

        if (lesson.getSummary() == null) {
            missing.add("an \"In short\" sentence");
        }

        if (lesson.getArea() == null) {
            missing.add("an area");
        }

        if (!missing.isEmpty()) {
            throw new BadRequestException(
                "Add " + String.join(" and ", missing) + " before publishing."
            );
        }
    }

    // Reuses a topic when its slug already exists, so "javascript" finds "JavaScript" (ADR-0016).
    private Set<Topic> findOrCreateTopics(List<String> names) {
        Map<String, Topic> bySlug = new LinkedHashMap<>();

        for (String raw : names) {
            String name = raw.trim().replaceAll("\\s+", " ");
            String slug = Slugs.forTopic(name);

            if (slug.isEmpty() || slug.length() > 60) {
                throw new BadRequestException(
                    "\"" + name + "\" can't be used as a language or tool."
                );
            }

            bySlug.computeIfAbsent(slug, key -> topicRepository.findBySlug(key)
                .orElseGet(() -> topicRepository.save(newTopic(name, key))));
        }

        return new LinkedHashSet<>(bySlug.values());
    }

    private Topic newTopic(String name, String slug) {
        Topic topic = new Topic();
        topic.setName(name);
        topic.setSlug(slug);
        return topic;
    }

    // Treats "   " as empty, so a summary of spaces never counts as written.
    private String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }

    private AdminLessonResponse toResponse(Lesson lesson) {
        // A Set has no order, so sort the names to keep responses stable.
        List<String> topicNames = lesson.getTopics().stream()
            .map(Topic::getName)
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .toList();

        return new AdminLessonResponse(
            lesson.getId(),
            lesson.getTitle(),
            lesson.getSlug(),
            lesson.getSummary(),
            lesson.getArea(),
            lesson.getStatus(),
            topicNames,
            lesson.getPublishedAt(),
            lesson.getCreatedAt(),
            lesson.getUpdatedAt()
        );
    }

    // Turns what the admin typed into a LIKE pattern, or null for "any title".
    // %, _ and ! mean something to LIKE, so each gets a ! in front to make it literal.
    private String titlePattern(String q) {
        if (q == null || q.isBlank()) {
            return null;
        }

        String escaped = q.trim()
            .toLowerCase(Locale.ROOT)
            .replace("!", "!!")
            .replace("%", "!%")
            .replace("_", "!_");

        return "%" + escaped + "%";
    }
}
