package com.abodebase.api.content.service.block;

import com.abodebase.api.content.dto.BlockRequest;
import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.PublishedBlock;
import com.abodebase.api.content.entity.ContentBlock;
import com.abodebase.api.content.entity.Image;

import java.util.Set;
import java.util.UUID;

/**
 * Does the casting once, so each handler works with its own classes:
 * HeadingBlock and HeadingBlockRequest rather than the shared base types.
 */
public abstract class TypedBlockHandler<B extends ContentBlock, R extends BlockRequest>
    implements BlockHandler {

    private final Class<B> blockClass;
    private final Class<R> requestClass;

    protected TypedBlockHandler(Class<B> blockClass, Class<R> requestClass) {
        this.blockClass = blockClass;
        this.requestClass = requestClass;
    }

    protected abstract B newBlock();

    protected abstract void fill(B block, R request);

    // For blocks that need their lesson, such as an image, which must be the
    // lesson's own. The others only need fill(block, request).
    protected void fill(B block, R request, UUID documentId) {
        fill(block, request);
    }

    protected abstract BlockResponse describe(B block);

    protected abstract PublishedBlock publish(B block);

    // Null when the block is ready to publish.
    protected abstract String problem(B block);

    // Most blocks show no images.
    protected Set<Image> images(B block) {
        return Set.of();
    }

    @Override
    public ContentBlock create(BlockRequest request, UUID documentId) {
        B block = newBlock();
        fill(block, requestClass.cast(request), documentId);
        return block;
    }

    @Override
    public void update(ContentBlock block, BlockRequest request, UUID documentId) {
        fill(blockClass.cast(block), requestClass.cast(request), documentId);
    }

    @Override
    public BlockResponse toResponse(ContentBlock block) {
        return describe(blockClass.cast(block));
    }

    @Override
    public PublishedBlock toPublished(ContentBlock block) {
        return publish(blockClass.cast(block));
    }

    @Override
    public String problemBeforePublishing(ContentBlock block) {
        return problem(blockClass.cast(block));
    }

    @Override
    public Set<Image> imagesUsed(ContentBlock block) {
        return images(blockClass.cast(block));
    }

    // ============================================
    // Helpers for the handlers
    // ============================================

    // Empty or only spaces counts as nothing written yet.
    protected static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
