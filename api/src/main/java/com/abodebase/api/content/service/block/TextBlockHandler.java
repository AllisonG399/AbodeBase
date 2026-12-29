package com.abodebase.api.content.service.block;

import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.PublishedBlock;
import com.abodebase.api.content.dto.TextBlockRequest;
import com.abodebase.api.content.dto.TextBlockResponse;
import com.abodebase.api.content.entity.TextBlock;

import org.springframework.stereotype.Component;

@Component
public class TextBlockHandler extends TypedBlockHandler<TextBlock, TextBlockRequest> {

    public TextBlockHandler() {
        super(TextBlock.class, TextBlockRequest.class);
    }

    @Override
    public BlockType type() {
        return BlockType.TEXT;
    }

    @Override
    protected TextBlock newBlock() {
        return new TextBlock();
    }

    // Kept as written: spaces at the start of a line matter in Markdown lists.
    @Override
    protected void fill(TextBlock block, TextBlockRequest request) {
        block.setMarkdown(blankToNull(request.getMarkdown()));
    }

    @Override
    protected BlockResponse describe(TextBlock block) {
        return new TextBlockResponse(block.getId(), block.getDisplayOrder(), block.getMarkdown());
    }

    @Override
    protected PublishedBlock publish(TextBlock block) {
        return new PublishedBlock.Text(block.getId(), block.getMarkdown());
    }

    @Override
    protected String problem(TextBlock block) {
        return block.getMarkdown() == null ? "an empty text block" : null;
    }
}
