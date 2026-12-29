package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public class HeadingBlockResponse extends BlockResponse {

    // Empty while a draft.
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private final String text;

    public HeadingBlockResponse(UUID id, int displayOrder, String text) {
        super(id, displayOrder);
        this.text = text;
    }

    @Override
    public BlockType getType() {
        return BlockType.HEADING;
    }

    public String getText() {
        return text;
    }
}
