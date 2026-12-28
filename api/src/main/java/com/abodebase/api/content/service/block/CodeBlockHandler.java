package com.abodebase.api.content.service.block;

import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.PublishedBlock;
import com.abodebase.api.content.dto.CodeBlockRequest;
import com.abodebase.api.content.dto.CodeBlockResponse;
import com.abodebase.api.content.entity.CodeBlock;

import org.springframework.stereotype.Component;

@Component
public class CodeBlockHandler extends TypedBlockHandler<CodeBlock, CodeBlockRequest> {

    public CodeBlockHandler() {
        super(CodeBlock.class, CodeBlockRequest.class);
    }

    @Override
    public BlockType type() {
        return BlockType.CODE;
    }

    @Override
    protected CodeBlock newBlock() {
        return new CodeBlock();
    }

    // Kept exactly as written: indentation is part of the code.
    @Override
    protected void fill(CodeBlock block, CodeBlockRequest request) {
        block.setLanguage(request.getLanguage());
        block.setCode(blankToNull(request.getCode()));
    }

    @Override
    protected BlockResponse describe(CodeBlock block) {
        return new CodeBlockResponse(
            block.getId(),
            block.getDisplayOrder(),
            block.getLanguage(),
            block.getCode()
        );
    }

    @Override
    protected PublishedBlock publish(CodeBlock block) {
        return new PublishedBlock.Code(block.getId(), block.getLanguage(), block.getCode());
    }

    @Override
    protected String problem(CodeBlock block) {
        return block.getCode() == null ? "an empty code block" : null;
    }
}
