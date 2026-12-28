package com.abodebase.api.content.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

/**
 * One section's blocks in their new order, as part of a BlockLayoutRequest.
 */
public class SectionLayoutRequest {

    @NotNull(message = "Section ID is required")
    private UUID sectionId;

    @NotNull(message = "Block order is required")
    @Size(max = 100, message = "A section can have at most 100 blocks")
    private List<@NotNull(message = "Block ID is required") UUID> blockIds;

    // ============================================
    // Getters and Setters
    // ============================================

    public UUID getSectionId() {
        return sectionId;
    }

    public void setSectionId(UUID sectionId) {
        this.sectionId = sectionId;
    }

    public List<UUID> getBlockIds() {
        return blockIds;
    }

    public void setBlockIds(List<UUID> blockIds) {
        this.blockIds = blockIds;
    }
}
