package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.LessonFiltersResponse;
import com.abodebase.api.content.dto.LessonSort;
import com.abodebase.api.content.dto.PageResponse;
import com.abodebase.api.content.dto.PublicLessonResponse;
import com.abodebase.api.content.dto.TopicResponse;
import com.abodebase.api.content.dto.Area;
import com.abodebase.api.content.entity.Lesson;
import com.abodebase.api.content.dto.LessonStatus;
import com.abodebase.api.content.entity.Topic;
import com.abodebase.api.content.repository.LessonRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 * What visitors can read: published lessons only, whether or not they are in
 * a course (ADR-0015). Drafts and archived lessons are treated as if they
 * did not exist.
 */
@Service
public class PublicLessonService {

    private static final Comparator<Topic> BY_NAME =
        Comparator.comparing(Topic::getName, String.CASE_INSENSITIVE_ORDER);

    private final LessonRepository lessonRepository;

    public PublicLessonService(
        LessonRepository lessonRepository
    ) {
        this.lessonRepository = lessonRepository;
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
        PageRequest request = PageRequest.of(page, size, toSort(sort));

        return PageResponse.from(
            lessonRepository.findByFilters(LessonStatus.PUBLISHED, area, topicSlug, request),
            this::toResponse
        );
    }

    // ============================================
    // One Lesson
    // ============================================

    @Transactional(readOnly = true)
    public PublicLessonResponse getLesson(String slug) {
        return lessonRepository.findBySlugAndStatus(slug, LessonStatus.PUBLISHED)
            .map(this::toResponse)
            .orElseThrow(() -> new BadRequestException("Lesson not found."));
    }

    // ============================================
    // Filters
    // ============================================

    // Only areas and topics that published lessons use.
    @Transactional(readOnly = true)
    public LessonFiltersResponse getFilters() {
        List<Area> areas = lessonRepository.findAreasInUse(LessonStatus.PUBLISHED).stream()
            .sorted()
            .toList();

        List<TopicResponse> topics = lessonRepository.findTopicsInUse(LessonStatus.PUBLISHED).stream()
            .sorted(BY_NAME)
            .map(this::toTopicResponse)
            .toList();

        return new LessonFiltersResponse(areas, topics);
    }

    // ============================================
    // Helpers
    // ============================================

    // Ties are broken by title, so the order never changes between requests.
    private Sort toSort(LessonSort sort) {
        if (sort == LessonSort.TITLE) {
            return Sort.by(Sort.Order.asc("title"));
        }

        return Sort.by(Sort.Order.desc("publishedAt"), Sort.Order.asc("title"));
    }

    private PublicLessonResponse toResponse(Lesson lesson) {
        List<TopicResponse> topics = lesson.getTopics().stream()
            .sorted(BY_NAME)
            .map(this::toTopicResponse)
            .toList();

        return new PublicLessonResponse(
            lesson.getSlug(),
            lesson.getTitle(),
            lesson.getSummary(),
            lesson.getArea(),
            topics,
            lesson.getPublishedAt(),
            lesson.getUpdatedAt()
        );
    }

    private TopicResponse toTopicResponse(Topic topic) {
        return new TopicResponse(topic.getName(), topic.getSlug());
    }
}
