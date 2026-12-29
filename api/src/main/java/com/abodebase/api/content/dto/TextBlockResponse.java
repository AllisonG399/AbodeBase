package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public class TextBlockResponse extends BlockResponse {

    // Empty while a draft.
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private final String markdown;

    public TextBlockResponse(UUID id, int displayOrder, String markdown) {
        super(id, displayOrder);
        this.markdown = markdown;
    }

    @Override
    public BlockType getType() {
        return BlockType.TEXT;
    }

    public String getMarkdown() {
        return markdown;
    }
}
