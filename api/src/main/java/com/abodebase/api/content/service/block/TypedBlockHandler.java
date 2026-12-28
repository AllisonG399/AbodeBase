package com.abodebase.api.content.service.block;

import com.abodebase.api.content.dto.BlockRequest;
import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.PublishedBlock;
import com.abodebase.api.content.entity.ContentBlock;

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

    protected abstract BlockResponse describe(B block);

    protected abstract PublishedBlock publish(B block);

    // Null when the block is ready to publish.
    protected abstract String problem(B block);

    @Override
    public ContentBlock create(BlockRequest request) {
        B block = newBlock();
        fill(block, requestClass.cast(request));
        return block;
    }

    @Override
    public void update(ContentBlock block, BlockRequest request) {
        fill(blockClass.cast(block), requestClass.cast(request));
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

    // ============================================
    // Helpers for the handlers
    // ============================================

    // Empty or only spaces counts as nothing written yet.
    protected static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
