package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * One section of a lesson, as the editor sees it.
 */
public class SectionResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID id;

    // Empty while a draft.
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String title;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private int displayOrder;

    public SectionResponse(UUID id, String title, int displayOrder) {
        this.id = id;
        this.title = title;
        this.displayOrder = displayOrder;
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

    public int getDisplayOrder() {
        return displayOrder;
    }
}
