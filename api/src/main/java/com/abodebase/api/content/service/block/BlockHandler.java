package com.abodebase.api.content.service.block;

import com.abodebase.api.content.dto.BlockRequest;
import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.PublishedBlock;
import com.abodebase.api.content.entity.ContentBlock;
import com.abodebase.api.content.entity.Image;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Knows one block type (ADR-0017): how to make its entity from a request, how
 * to apply an edit, and how to describe it. BlockService picks a handler by
 * type, so adding a type means adding a handler, never changing the others.
 */
public interface BlockHandler {

    BlockType type();

    // A new, unsaved block filled from the request. The caller sets its
    // section and position. documentId is the lesson's document, for blocks
    // that point to something of their lesson's, such as an image.
    ContentBlock create(BlockRequest request, UUID documentId);

    // The block and the request are always of this handler's type.
    void update(ContentBlock block, BlockRequest request, UUID documentId);

    BlockResponse toResponse(ContentBlock block);

    // The block as stored in the published copy.
    PublishedBlock toPublished(ContentBlock block);

    // What stops it being published, such as "an empty heading", or null.
    String problemBeforePublishing(ContentBlock block);

    // The images the block shows, recorded with the published copy so an
    // image is never deleted while readers can see it. Most blocks show none.
    default Set<Image> imagesUsed(ContentBlock block) {
        return Set.of();
    }

    default Set<UUID> imageIdsUsed(ContentBlock block) {
        Set<UUID> ids = new HashSet<>();
        for (Image image : imagesUsed(block)) {
            ids.add(image.getId());
        }
        return ids;
    }
}
