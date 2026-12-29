package com.abodebase.api.content.service.block;

import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.PublishedBlock;
import com.abodebase.api.content.dto.HeadingBlockRequest;
import com.abodebase.api.content.dto.HeadingBlockResponse;
import com.abodebase.api.content.entity.HeadingBlock;

import org.springframework.stereotype.Component;

@Component
public class HeadingBlockHandler extends TypedBlockHandler<HeadingBlock, HeadingBlockRequest> {

    public HeadingBlockHandler() {
        super(HeadingBlock.class, HeadingBlockRequest.class);
    }

    @Override
    public BlockType type() {
        return BlockType.HEADING;
    }

    @Override
    protected HeadingBlock newBlock() {
        return new HeadingBlock();
    }

    // A heading is one line, so spaces around it are dropped.
    @Override
    protected void fill(HeadingBlock block, HeadingBlockRequest request) {
        String text = blankToNull(request.getText());
        block.setText(text == null ? null : text.trim());
    }

    @Override
    protected BlockResponse describe(HeadingBlock block) {
        return new HeadingBlockResponse(block.getId(), block.getDisplayOrder(), block.getText());
    }

    @Override
    protected PublishedBlock publish(HeadingBlock block) {
        return new PublishedBlock.Heading(block.getId(), block.getText());
    }

    @Override
    protected String problem(HeadingBlock block) {
        return block.getText() == null ? "an empty heading" : null;
    }
}
