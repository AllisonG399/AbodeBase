package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * A language, tool or topic (ADR-0016). The slug is what filter links use.
 */
public class TopicResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String slug;

    public TopicResponse(String name, String slug) {
        this.name = name;
        this.slug = slug;
    }

    // ============================================
    // Getters
    // ============================================

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }
}
