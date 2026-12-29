package com.abodebase.api.content.dto;

import jakarta.validation.constraints.Size;

/**
 * Adds or renames a section. The title may be empty while the lesson is a
 * draft; publishing checks that every section has one.
 */
public class SectionRequest {

    @Size(max = 120, message = "Section title must be at most 120 characters")
    private String title;

    // ============================================
    // Getters and Setters
    // ============================================

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
