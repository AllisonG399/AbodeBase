package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.LessonFiltersResponse;
import com.abodebase.api.content.dto.LessonSort;
import com.abodebase.api.content.dto.PageResponse;
import com.abodebase.api.content.dto.PublicLessonDetailResponse;
import com.abodebase.api.content.dto.PublicLessonResponse;
import com.abodebase.api.content.dto.PublicLessonResponse.LessonCounts;
import com.abodebase.api.content.dto.PublishedDocument;
import com.abodebase.api.content.dto.TopicResponse;
import com.abodebase.api.content.dto.Area;
import com.abodebase.api.content.dto.LessonStatus;
import com.abodebase.api.content.entity.PublishedContent;
import com.abodebase.api.content.entity.Topic;
import com.abodebase.api.content.repository.PublishedContentRepository;
import com.abodebase.api.content.repository.PublishedLessonRow;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.util.Comparator;
import java.util.List;

/**
 * What visitors can read: published lessons only, whether or not they are in
 * a course (ADR-0015). Drafts and archived lessons are treated as if they
 * did not exist.
 *
 * Everything comes from the published copy (ADR-0006), never the lesson's own
 * details or blocks, which hold the draft: edits reach readers only when the
 * admin presses "Publish changes".
 */
@Service
public class PublicLessonService {

    private static final Comparator<Topic> BY_NAME =
        Comparator.comparing(Topic::getName, String.CASE_INSENSITIVE_ORDER);

    private final PublishedContentRepository publishedRepository;
    private final ObjectMapper objectMapper;

    public PublicLessonService(
        PublishedContentRepository publishedRepository,
        ObjectMapper objectMapper
    ) {
        this.publishedRepository = publishedRepository;
        this.objectMapper = objectMapper;
    }

    // ============================================
    // List
    // ============================================

    @Transactional(readOnly = true)
    public PageResponse<PublicLessonResponse> listLessons(
        Area area,
        String topicSlug,
        LessonSort sort,
        int page,
        int size
    ) {
        PageRequest request = PageRequest.of(page, size);
        Page<PublishedLessonRow> rows = sort == LessonSort.TITLE
            ? publishedRepository.findByTitle(LessonStatus.PUBLISHED, area, topicSlug, request)
            : publishedRepository.findNewest(LessonStatus.PUBLISHED, area, topicSlug, request);

        return PageResponse.from(rows, this::toResponse);
    }

    // ============================================
    // One Lesson
    // ============================================

    @Transactional(readOnly = true)
    public PublicLessonDetailResponse getLesson(String slug) {
        PublishedLessonRow row = publishedRepository.findBySlug(slug, LessonStatus.PUBLISHED)
            .orElseThrow(() -> new BadRequestException("Lesson not found."));
        PublishedContent copy = row.copy();

        return new PublicLessonDetailResponse(
            row.slug(),
            copy.getTitle(),
            copy.getSummary(),
            copy.getArea(),
            topicsOf(copy),
            row.firstPublishedAt(),
            copy.getPublishedAt(),
            readDocument(copy)
        );
    }

    // ============================================
    // Filters
    // ============================================

    // Only areas and topics that published lessons use.
    @Transactional(readOnly = true)
    public LessonFiltersResponse getFilters() {
        List<Area> areas = publishedRepository.findAreasInUse(LessonStatus.PUBLISHED).stream()
            .sorted()
            .toList();

        List<TopicResponse> topics = publishedRepository.findTopicsInUse(LessonStatus.PUBLISHED).stream()
            .sorted(BY_NAME)
            .map(this::toTopicResponse)
            .toList();

        return new LessonFiltersResponse(areas, topics);
    }

    // ============================================
    // Helpers
    // ============================================

    private PublicLessonResponse toResponse(PublishedLessonRow row) {
        PublishedContent copy = row.copy();
        // A page is at most 50 lessons, so reading each copy is cheap.
        LessonCounts counts = LessonCounts.of(readDocument(copy));

        return new PublicLessonResponse(
            row.slug(),
            copy.getTitle(),
            copy.getSummary(),
            copy.getArea(),
            topicsOf(copy),
            row.firstPublishedAt(),
            copy.getPublishedAt(),
            counts.sections(),
            counts.keyWords(),
            counts.quizzes()
        );
    }

    private List<TopicResponse> topicsOf(PublishedContent copy) {
        return copy.getTopics().stream()
            .sorted(BY_NAME)
            .map(this::toTopicResponse)
            .toList();
    }

    /**
     * The reader handles only the current format. A change to the format
     * converts every stored copy in a migration (AGENTS.md), so an older
     * version here is a bug, reported as an unexpected error.
     */
    private PublishedDocument readDocument(PublishedContent copy) {
        if (copy.getFormatVersion() != PublishService.FORMAT_VERSION) {
            throw new IllegalStateException(
                "Published copy " + copy.getDocumentId() + " has format version "
                    + copy.getFormatVersion() + ", expected " + PublishService.FORMAT_VERSION
            );
        }
        return objectMapper.readValue(copy.getContent(), PublishedDocument.class);
    }

    private TopicResponse toTopicResponse(Topic topic) {
        return new TopicResponse(topic.getName(), topic.getSlug());
    }
}
