package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public class CodeBlockResponse extends BlockResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final CodeLanguage language;

    // Empty while a draft.
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private final String code;

    public CodeBlockResponse(UUID id, int displayOrder, CodeLanguage language, String code) {
        super(id, displayOrder);
        this.language = language;
        this.code = code;
    }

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
}
