package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * An uploaded image: where it is and its size, so a page can keep its space
 * while it loads.
 */
public class ImageResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final UUID id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final String url;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final int width;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final int height;

    public ImageResponse(UUID id, String url, int width, int height) {
        this.id = id;
        this.url = url;
        this.width = width;
        this.height = height;
    }

    // ============================================
    // Getters
    // ============================================

    public UUID getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
