package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

/**
 * One section with its blocks in order, as the editor loads them.
 */
public class SectionContentResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final UUID id;

    // Empty while a draft.
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private final String title;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final int displayOrder;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final List<BlockResponse> blocks;

    public SectionContentResponse(
        UUID id,
        String title,
        int displayOrder,
        List<BlockResponse> blocks
    ) {
        this.id = id;
        this.title = title;
        this.displayOrder = displayOrder;
        this.blocks = blocks;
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

    public List<BlockResponse> getBlocks() {
        return blocks;
    }
}
