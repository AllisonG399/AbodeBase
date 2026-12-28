package com.abodebase.api.content.dto;

import jakarta.validation.constraints.Size;

/**
 * A heading (H3) inside a section. The text may be empty while a draft.
 */
public class HeadingBlockRequest extends BlockRequest {

    @Size(max = 120, message = "Heading must be at most 120 characters")
    private String text;

    @Override
    public BlockType getType() {
        return BlockType.HEADING;
    }

    // ============================================
    // Getters and Setters
    // ============================================

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
