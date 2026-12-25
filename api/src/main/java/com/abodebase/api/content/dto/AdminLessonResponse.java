package com.abodebase.api.content.dto;

import com.abodebase.api.content.entity.Area;
import com.abodebase.api.content.entity.LessonStatus;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class AdminLessonResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String slug;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String summary;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Area area;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LessonStatus status;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> topics;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime publishedAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updatedAt;

    public AdminLessonResponse(
        UUID id,
        String title,
        String slug,
        String summary,
        Area area,
        LessonStatus status,
        List<String> topics,
        LocalDateTime publishedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        this.id = id;
        this.title = title;
        this.slug = slug;
        this.summary = summary;
        this.area = area;
        this.status = status;
        this.topics = topics;
        this.publishedAt = publishedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ============================================
    // Getters
    // ============================================

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSlug() {
        return slug;
    }

    public String getSummary() {
        return summary;
    }

    public Area getArea() {
        return area;
    }

    public LessonStatus getStatus() {
        return status;
    }

    public List<String> getTopics() {
        return topics;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
