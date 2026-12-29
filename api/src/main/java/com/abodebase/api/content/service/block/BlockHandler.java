package com.abodebase.api.content.service.block;

import com.abodebase.api.content.dto.BlockRequest;
import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.PublishedBlock;
import com.abodebase.api.content.entity.ContentBlock;

/**
 * Knows one block type (ADR-0017): how to make its entity from a request, how
 * to apply an edit, and how to describe it. BlockService picks a handler by
 * type, so adding a type means adding a handler, never changing the others.
 */
public interface BlockHandler {

    BlockType type();

    // A new, unsaved block filled from the request. The caller sets its
    // section and position.
    ContentBlock create(BlockRequest request);

    // The block and the request are always of this handler's type.
    void update(ContentBlock block, BlockRequest request);

    BlockResponse toResponse(ContentBlock block);

    // The block as stored in the published copy.
    PublishedBlock toPublished(ContentBlock block);

    // What stops it being published, such as "an empty heading", or null.
    String problemBeforePublishing(ContentBlock block);
}
