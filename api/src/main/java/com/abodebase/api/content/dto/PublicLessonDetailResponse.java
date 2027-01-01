package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * One published lesson with its body, for the lesson page. Lists use
 * PublicLessonResponse alone, so they never carry every lesson's content.
 */
public class PublicLessonDetailResponse extends PublicLessonResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final PublishedDocument content;

    public PublicLessonDetailResponse(
        String slug,
        String title,
        String summary,
        Area area,
        List<TopicResponse> topics,
        LocalDateTime publishedAt,
        LocalDateTime updatedAt,
        PublishedDocument content
    ) {
        this(slug, title, summary, area, topics, publishedAt, updatedAt, content, LessonCounts.of(content));
    }

    private PublicLessonDetailResponse(
        String slug,
        String title,
        String summary,
        Area area,
        List<TopicResponse> topics,
        LocalDateTime publishedAt,
        LocalDateTime updatedAt,
        PublishedDocument content,
        LessonCounts counts
    ) {
        super(
            slug,
            title,
            summary,
            area,
            topics,
            publishedAt,
            updatedAt,
            counts.sections(),
            counts.keyWords(),
            counts.quizzes()
        );
        this.content = content;
    }

    public PublishedDocument getContent() {
        return content;
    }
}
