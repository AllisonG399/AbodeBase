package com.abodebase.api.content.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

/**
 * The lesson's sections in their new order. It must list every section of the
 * lesson exactly once; the service checks that.
 */
public class SectionOrderRequest {

    @NotNull(message = "Section order is required")
    @Size(max = 200, message = "A lesson can have at most 200 sections")
    private List<@NotNull(message = "Section ID is required") UUID> sectionIds;

    // ============================================
    // Getters and Setters
    // ============================================

    public List<UUID> getSectionIds() {
        return sectionIds;
    }

    public void setSectionIds(List<UUID> sectionIds) {
        this.sectionIds = sectionIds;
    }
}
