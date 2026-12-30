package com.abodebase.api.content.service.block;

import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.KeyWordBlockRequest;
import com.abodebase.api.content.dto.KeyWordBlockResponse;
import com.abodebase.api.content.dto.PublishedBlock;
import com.abodebase.api.content.entity.KeyWordBlock;

import org.springframework.stereotype.Component;

@Component
public class KeyWordBlockHandler extends TypedBlockHandler<KeyWordBlock, KeyWordBlockRequest> {

    public KeyWordBlockHandler() {
        super(KeyWordBlock.class, KeyWordBlockRequest.class);
    }

    @Override
    public BlockType type() {
        return BlockType.KEY_WORD;
    }

    @Override
    protected KeyWordBlock newBlock() {
        return new KeyWordBlock();
    }

    // The term is one short line, so spaces around it are dropped. The
    // definition is kept as written.
    @Override
    protected void fill(KeyWordBlock block, KeyWordBlockRequest request) {
        String term = blankToNull(request.getTerm());
        block.setTerm(term == null ? null : term.trim());
        block.setDefinition(blankToNull(request.getDefinition()));
    }

    @Override
    protected BlockResponse describe(KeyWordBlock block) {
        return new KeyWordBlockResponse(
            block.getId(),
            block.getDisplayOrder(),
            block.getTerm(),
            block.getDefinition()
        );
    }

    @Override
    protected PublishedBlock publish(KeyWordBlock block) {
        return new PublishedBlock.KeyWord(block.getId(), block.getTerm(), block.getDefinition());
    }

    // Read inside "Fix N things before publishing: ...", so it names the
    // missing part.
    @Override
    protected String problem(KeyWordBlock block) {
        if (block.getTerm() == null && block.getDefinition() == null) {
            return "an empty key word";
        }
        if (block.getTerm() == null) {
            return "a key word with no term";
        }
        if (block.getDefinition() == null) {
            return "a key word with no definition";
        }
        return null;
    }
}
