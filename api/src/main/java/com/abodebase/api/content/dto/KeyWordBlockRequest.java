package com.abodebase.api.content.dto;

import jakarta.validation.constraints.Size;

/**
 * A key word and its definition, shown in the lesson's vocabulary list.
 * Both may be empty while a draft. The definition is plain text.
 */
public class KeyWordBlockRequest extends BlockRequest {

    @Size(max = 80, message = "Term must be at most 80 characters")
    private String term;

    @Size(max = 500, message = "Definition must be at most 500 characters")
    private String definition;

    @Override
    public BlockType getType() {
        return BlockType.KEY_WORD;
    }

    // ============================================
    // Getters and Setters
    // ============================================

    public String getTerm() {
        return term;
    }

    public void setTerm(String term) {
        this.term = term;
    }

    public String getDefinition() {
        return definition;
    }

    public void setDefinition(String definition) {
        this.definition = definition;
    }
}
