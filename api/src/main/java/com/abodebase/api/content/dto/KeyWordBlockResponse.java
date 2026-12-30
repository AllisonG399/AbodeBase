package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public class KeyWordBlockResponse extends BlockResponse {

    // Both empty while a draft.
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private final String term;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private final String definition;

    public KeyWordBlockResponse(UUID id, int displayOrder, String term, String definition) {
        super(id, displayOrder);
        this.term = term;
        this.definition = definition;
    }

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
}
