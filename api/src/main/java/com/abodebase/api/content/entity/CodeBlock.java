package com.abodebase.api.content.entity;

import jakarta.persistence.*;

import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.CodeLanguage;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * A piece of code with its language, shown with a copy button. Stored in
 * code_blocks, joined to content_blocks on block_id.
 */
@Entity
@Table(name = "code_blocks")
@DiscriminatorValue("CODE")
@PrimaryKeyJoinColumn(name = "block_id")
public class CodeBlock extends ContentBlock {

    // ============================================
    // Fields
    // ============================================

    // Stored as text; without @JdbcTypeCode, Hibernate expects a MySQL ENUM column.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "language", nullable = false, length = 20)
    private CodeLanguage language;

    // Empty while a draft. The column is TEXT; the API sets the length limit.
    @Column(name = "code")
    private String code;

    // ============================================
    // Getters
    // ============================================

    @Override
    public BlockType getType() {
        return BlockType.CODE;
    }

    public CodeLanguage getLanguage() {
        return language;
    }

    public String getCode() {
        return code;
    }

    // ============================================
    // Setters
    // ============================================

    public void setLanguage(CodeLanguage language) {
        this.language = language;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
