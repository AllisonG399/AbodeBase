package com.abodebase.api.content.entity;

import jakarta.persistence.*;

import com.abodebase.api.content.dto.BlockType;

/**
 * A key word and its definition. Readers see it in the vocabulary list beside
 * the lesson (above it on phones), in lesson order, never inside the text.
 * Stored in key_word_blocks, joined to content_blocks on block_id.
 */
@Entity
@Table(name = "key_word_blocks")
@DiscriminatorValue("KEY_WORD")
@PrimaryKeyJoinColumn(name = "block_id")
public class KeyWordBlock extends ContentBlock {

    // ============================================
    // Fields
    // ============================================

    // Both may be empty while a draft; required before publishing.
    @Column(name = "term", length = 80)
    private String term;

    // Plain text, never Markdown or HTML.
    @Column(name = "definition", length = 500)
    private String definition;

    // ============================================
    // Getters
    // ============================================

    @Override
    public BlockType getType() {
        return BlockType.KEY_WORD;
    }

    public String getTerm() {
        return term;
    }

    public String getDefinition() {
        return definition;
    }

    // ============================================
    // Setters
    // ============================================

    public void setTerm(String term) {
        this.term = term;
    }

    public void setDefinition(String definition) {
        this.definition = definition;
    }
}
