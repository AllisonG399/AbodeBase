package com.abodebase.api.content.dto;

import jakarta.validation.constraints.Size;

/**
 * A paragraph or list in simple Markdown (bold, inline code, links, lists).
 * It may be empty while a draft.
 */
public class TextBlockRequest extends BlockRequest {

    @Size(max = 10000, message = "Text must be at most 10,000 characters")
    private String markdown;

    @Override
    public BlockType getType() {
        return BlockType.TEXT;
    }

    // ============================================
    // Getters and Setters
    // ============================================

    public String getMarkdown() {
        return markdown;
    }

    public void setMarkdown(String markdown) {
        this.markdown = markdown;
    }
}
