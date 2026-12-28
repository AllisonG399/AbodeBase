package com.abodebase.api.content.entity;

import jakarta.persistence.*;

import com.abodebase.api.content.dto.BlockType;

/**
 * A paragraph of simple Markdown: bold, inline code, links and lists.
 * Never rendered as HTML (ADR-0013). Stored in text_blocks, joined to
 * content_blocks on block_id.
 */
@Entity
@Table(name = "text_blocks")
@DiscriminatorValue("TEXT")
@PrimaryKeyJoinColumn(name = "block_id")
public class TextBlock extends ContentBlock {

    // ============================================
    // Fields
    // ============================================

    // Empty while a draft. The column is TEXT; the API sets the length limit.
    @Column(name = "markdown")
    private String markdown;

    // ============================================
    // Getters
    // ============================================

    @Override
    public BlockType getType() {
        return BlockType.TEXT;
    }

    public String getMarkdown() {
        return markdown;
    }

    // ============================================
    // Setters
    // ============================================

    public void setMarkdown(String markdown) {
        this.markdown = markdown;
    }
}
