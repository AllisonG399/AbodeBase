package com.abodebase.api.content.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * A code example. The language is always required, because readers see it
 * and the reader colours the code by it; the code may be empty while a draft.
 */
public class CodeBlockRequest extends BlockRequest {

    @NotNull(message = "Choose a language")
    private CodeLanguage language;

    @Size(max = 10000, message = "Code must be at most 10,000 characters")
    private String code;

    @Override
    public BlockType getType() {
        return BlockType.CODE;
    }

    // ============================================
    // Getters and Setters
    // ============================================

    public CodeLanguage getLanguage() {
        return language;
    }

    public void setLanguage(CodeLanguage language) {
        this.language = language;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
