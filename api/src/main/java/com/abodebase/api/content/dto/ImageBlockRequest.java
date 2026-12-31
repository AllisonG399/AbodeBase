package com.abodebase.api.content.dto;

import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * A picture block. The file is uploaded first and named here by its ID; it
 * must belong to the same lesson. Everything may be empty while a draft:
 * publishing needs the image and its description.
 */
public class ImageBlockRequest extends BlockRequest {

    private UUID imageId;

    @Size(max = 250, message = "Description must be at most 250 characters")
    private String description;

    @Size(max = 200, message = "Caption must be at most 200 characters")
    private String caption;

    @Override
    public BlockType getType() {
        return BlockType.IMAGE;
    }

    // ============================================
    // Getters and Setters
    // ============================================

    public UUID getImageId() {
        return imageId;
    }

    public void setImageId(UUID imageId) {
        this.imageId = imageId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }
}
