package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.AdminLessonResponse;
import com.abodebase.api.content.dto.LessonStatus;
import com.abodebase.api.content.dto.PublishedBlock;
import com.abodebase.api.content.dto.PublishedDocument;
import com.abodebase.api.content.entity.ContentBlock;
import com.abodebase.api.content.entity.ContentSection;
import com.abodebase.api.content.entity.Lesson;
import com.abodebase.api.content.entity.PublishedContent;
import com.abodebase.api.content.repository.ContentBlockRepository;
import com.abodebase.api.content.repository.ContentSectionRepository;
import com.abodebase.api.content.repository.PublishedContentRepository;
import com.abodebase.api.content.service.block.BlockHandler;
import com.abodebase.api.content.service.block.BlockHandlers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Publishes a lesson: checks the draft, then saves the read-only copy that
 * readers see (ADR-0006). The copy holds everything readers see: the title,
 * "In short", area and languages and tools, and the sections and blocks as one
 * JSON document. Publishing again replaces the copy, so draft edits reach
 * readers only when the admin presses "Publish changes".
 */
@Service
public class PublishService {

    private static final Logger log = LoggerFactory.getLogger(PublishService.class);

    // The shape of PublishedDocument. Change it only with a migration that
    // converts the stored copies (AGENTS.md).
    static final int FORMAT_VERSION = 1;

    // A long list helps nobody; the admin fixes these and tries again.
    private static final int MAX_PROBLEMS_LISTED = 10;

    private final LessonContentLookup lookup;
    private final ContentSectionRepository sectionRepository;
    private final ContentBlockRepository blockRepository;
    private final PublishedContentRepository publishedRepository;
    private final BlockHandlers handlers;
    private final LessonService lessonService;
    private final ObjectMapper objectMapper;
    private final ImageCleanupService imageCleanup;

    public PublishService(
        LessonContentLookup lookup,
        ContentSectionRepository sectionRepository,
        ContentBlockRepository blockRepository,
        PublishedContentRepository publishedRepository,
        BlockHandlers handlers,
        LessonService lessonService,
        ObjectMapper objectMapper,
        ImageCleanupService imageCleanup
    ) {
        this.lookup = lookup;
        this.sectionRepository = sectionRepository;
        this.blockRepository = blockRepository;
        this.publishedRepository = publishedRepository;
        this.handlers = handlers;
        this.lessonService = lessonService;
        this.objectMapper = objectMapper;
        this.imageCleanup = imageCleanup;
    }

    // ============================================
    // Publish
    // ============================================

    /**
     * Publishes a draft, or replaces a published lesson's copy with its
     * current draft. Nothing is saved unless every check passes.
     */
    @Transactional
    public AdminLessonResponse publish(UUID lessonId) {
        Lesson lesson = lookup.findLesson(lessonId);
        if (lesson.getStatus() == LessonStatus.ARCHIVED) {
            throw new BadRequestException("Restore this lesson to a draft before publishing it.");
        }

        UUID documentId = lesson.getDocument().getId();
        List<ContentSection> sections =
            sectionRepository.findByDocumentIdOrderByDisplayOrderAsc(documentId);
        Map<UUID, List<ContentBlock>> blocksBySection = new LinkedHashMap<>();
        for (ContentSection section : sections) {
            blocksBySection.put(section.getId(), new ArrayList<>());
        }
        for (ContentBlock block :
            blockRepository.findBySectionDocumentIdOrderByDisplayOrderAsc(documentId)) {
            blocksBySection.get(block.getSection().getId()).add(block);
        }

        checkReady(lesson, sections, blocksBySection);

        PublishedContent copy = publishedRepository.findById(documentId)
            .orElseGet(() -> new PublishedContent(documentId));
        copy.setTitle(lesson.getTitle());
        copy.setSummary(lesson.getSummary());
        copy.setArea(lesson.getArea());
        copy.getTopics().clear();
        copy.getTopics().addAll(lesson.getTopics());
        copy.setContent(objectMapper.writeValueAsString(toDocument(sections, blocksBySection)));
        // The images readers will see, so none is deleted while they can.
        // Those the old copy showed and this one doesn't may now be unused.
        Set<UUID> released = new HashSet<>();
        copy.getImages().forEach(image -> released.add(image.getId()));
        copy.getImages().clear();
        for (List<ContentBlock> blocks : blocksBySection.values()) {
            for (ContentBlock block : blocks) {
                copy.getImages().addAll(handlerFor(block).imagesUsed(block));
            }
        }
        copy.getImages().forEach(image -> released.remove(image.getId()));
        imageCleanup.release(released);
        copy.setFormatVersion(FORMAT_VERSION);
        copy.setPublishedAt(LocalDateTime.now());
        publishedRepository.save(copy);

        // Only the first publish sets the lesson's date, so "Newest" stays honest.
        if (lesson.getPublishedAt() == null) {
            lesson.setPublishedAt(copy.getPublishedAt());
        }
        lesson.setStatus(LessonStatus.PUBLISHED);
        log.info("Lesson {} published", lessonId);

        return lessonService.getLesson(lessonId);
    }

    // ============================================
    // Helpers
    // ============================================

    /**
     * Lists every problem at once, so the admin can fix them in one go:
     * "Fix 2 things before publishing: section 2 needs a title; section 3 has
     * an empty code block."
     */
    private void checkReady(
        Lesson lesson,
        List<ContentSection> sections,
        Map<UUID, List<ContentBlock>> blocksBySection
    ) {
        List<String> problems = new ArrayList<>();

        if (lesson.getSummary() == null) {
            problems.add("add an \"In short\" sentence");
        }
        if (lesson.getArea() == null) {
            problems.add("choose an area");
        }
        if (sections.isEmpty()) {
            problems.add("add a section");
        }

        for (int i = 0; i < sections.size(); i++) {
            ContentSection section = sections.get(i);
            String name = "section " + (i + 1);
            List<ContentBlock> blocks = blocksBySection.get(section.getId());

            if (section.getTitle() == null) {
                problems.add(name + " needs a title");
            }
            if (blocks.isEmpty()) {
                problems.add(name + " has no blocks");
            }
            for (ContentBlock block : blocks) {
                String problem = handlerFor(block).problemBeforePublishing(block);
                if (problem != null) {
                    problems.add(name + " has " + problem);
                }
            }
        }

        if (problems.isEmpty()) {
            return;
        }

        List<String> listed = problems.subList(0, Math.min(problems.size(), MAX_PROBLEMS_LISTED));
        String more = problems.size() > listed.size()
            ? "; and " + (problems.size() - listed.size()) + " more"
            : "";
        throw new BadRequestException(
            "Fix " + problems.size() + (problems.size() == 1 ? " thing" : " things")
                + " before publishing: " + String.join("; ", listed) + more + "."
        );
    }

    private PublishedDocument toDocument(
        List<ContentSection> sections,
        Map<UUID, List<ContentBlock>> blocksBySection
    ) {
        List<PublishedDocument.Section> published = new ArrayList<>();
        for (ContentSection section : sections) {
            List<PublishedBlock> blocks = new ArrayList<>();
            for (ContentBlock block : blocksBySection.get(section.getId())) {
                blocks.add(handlerFor(block).toPublished(block));
            }
            published.add(new PublishedDocument.Section(section.getId(), section.getTitle(), blocks));
        }
        return new PublishedDocument(published);
    }

    private BlockHandler handlerFor(ContentBlock block) {
        return handlers.forType(block.getType());
    }
}
