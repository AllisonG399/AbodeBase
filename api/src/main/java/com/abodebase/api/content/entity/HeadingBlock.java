package com.abodebase.api.content.entity;

import jakarta.persistence.*;

import com.abodebase.api.content.dto.BlockType;

/**
 * A heading inside a section: the H3 level, below the lesson title (H1)
 * and the section title (H2). Stored in heading_blocks, joined to
 * content_blocks on block_id.
 */
@Entity
@Table(name = "heading_blocks")
@DiscriminatorValue("HEADING")
@PrimaryKeyJoinColumn(name = "block_id")
public class HeadingBlock extends ContentBlock {

    // ============================================
    // Fields
    // ============================================

    // Empty while a draft; required before publishing.
    @Column(name = "text", length = 120)
    private String text;

    // ============================================
    // Getters
    // ============================================

    @Override
    public BlockType getType() {
        return BlockType.HEADING;
    }

    public String getText() {
        return text;
    }

    // ============================================
    // Setters
    // ============================================

    public void setText(String text) {
        this.text = text;
    }
}
