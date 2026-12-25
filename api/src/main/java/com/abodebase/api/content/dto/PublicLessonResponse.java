package com.abodebase.api.content.dto;


import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * A published lesson as visitors see it, on the Learn page and the lesson page.
 * Summary and area are always present, because publishing requires them.
 * The lesson's sections and blocks join it in milestone 5.
 */
public class PublicLessonResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String slug;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String summary;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Area area;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private List<TopicResponse> topics;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime publishedAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updatedAt;

    public PublicLessonResponse(
        String slug,
        String title,
        String summary,
        Area area,
        List<TopicResponse> topics,
        LocalDateTime publishedAt,
        LocalDateTime updatedAt
    ) {
        this.slug = slug;
        this.title = title;
        this.summary = summary;
        this.area = area;
        this.topics = topics;
        this.publishedAt = publishedAt;
        this.updatedAt = updatedAt;
    }

    // ============================================
    // Getters
    // ============================================

    public String getSlug() {
        return slug;
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public Area getArea() {
        return area;
    }

    public List<TopicResponse> getTopics() {
        return topics;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
