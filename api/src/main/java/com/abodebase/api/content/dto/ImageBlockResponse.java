package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public class ImageBlockResponse extends BlockResponse {

    // All empty while a draft.
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private final ImageResponse image;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private final String description;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private final String caption;

    public ImageBlockResponse(
        UUID id,
        int displayOrder,
        ImageResponse image,
        String description,
        String caption
    ) {
        super(id, displayOrder);
        this.image = image;
        this.description = description;
        this.caption = caption;
    }

    @Override
    public BlockType getType() {
        return BlockType.IMAGE;
    }

    public ImageResponse getImage() {
        return image;
    }

    public String getDescription() {
        return description;
    }

    public String getCaption() {
        return caption;
    }
}
