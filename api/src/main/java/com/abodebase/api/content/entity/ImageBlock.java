package com.abodebase.api.content.entity;

import jakarta.persistence.*;

import com.abodebase.api.content.dto.BlockType;

/**
 * A picture with a description for screen readers and an optional caption.
 * Stored in image_blocks, joined to content_blocks on block_id. The file
 * itself is an Image, which outlives the block: the API deletes it only once
 * neither the draft nor the published copy uses it.
 */
@Entity
@Table(name = "image_blocks")
@DiscriminatorValue("IMAGE")
@PrimaryKeyJoinColumn(name = "block_id")
public class ImageBlock extends ContentBlock {

    // ============================================
    // Fields
    // ============================================

    // Empty until a file is chosen; required before publishing.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "image_id")
    private Image image;

    // What the picture shows, for screen readers; required before publishing.
    @Column(name = "description", length = 250)
    private String description;

    // Shown under the picture; optional.
    @Column(name = "caption", length = 200)
    private String caption;

    // ============================================
    // Getters
    // ============================================

    @Override
    public BlockType getType() {
        return BlockType.IMAGE;
    }

    public Image getImage() {
        return image;
    }

    public String getDescription() {
        return description;
    }

    public String getCaption() {
        return caption;
    }

    // ============================================
    // Setters
    // ============================================

    public void setImage(Image image) {
        this.image = image;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }
}
