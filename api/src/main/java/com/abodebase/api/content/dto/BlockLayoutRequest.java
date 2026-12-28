package com.abodebase.api.content.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Where every block of a lesson sits after a drag: each section with its
 * blocks in their new order. One request covers a move between sections, so
 * a block can never be lost halfway. It must name every section and every
 * block of the lesson exactly once; the service checks that.
 *
 * The order of the sections in this list is not used: sections are reordered
 * through their own endpoint.
 */
public class BlockLayoutRequest {

    @NotNull(message = "The layout is required")
    @Size(max = 200, message = "A lesson can have at most 200 sections")
    private List<@NotNull(message = "Section is required") @Valid SectionLayoutRequest> sections;

    // ============================================
    // Getters and Setters
    // ============================================

    public List<SectionLayoutRequest> getSections() {
        return sections;
    }

    public void setSections(List<SectionLayoutRequest> sections) {
        this.sections = sections;
    }
}
