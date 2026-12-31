package com.abodebase.api.content.dto;

/**
 * The kinds of content block. Each name is written into content_blocks.block_type,
 * so it must match the list in ck_content_blocks_type (V7__) and the entity's
 * @DiscriminatorValue. Every type needs a handler, or the API refuses to start
 * (BlockHandlers).
 */
public enum BlockType {
    HEADING,
    TEXT,
    CODE,
    KEY_WORD,
    IMAGE,
    QUIZ
}
