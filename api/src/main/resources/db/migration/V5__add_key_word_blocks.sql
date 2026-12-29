-- ============================================
-- AbodeBase Key Word Blocks Tables (milestone 6)
-- ============================================

-- Key word blocks
-- Shown to readers in a vocabulary list beside the lesson, not in its text.
-- The definition is plain text, never Markdown or HTML.
-- Both may be empty while a draft; the API requires them to publish.
CREATE TABLE key_word_blocks (
    block_id BINARY(16) NOT NULL,
    term VARCHAR(80) NULL,
    definition VARCHAR(500) NULL,

    PRIMARY KEY (block_id),

    CONSTRAINT fk_key_word_blocks_block
        FOREIGN KEY (block_id)
        REFERENCES content_blocks (id)
        ON DELETE CASCADE
);

-- A CHECK can't be edited in place, so the list of block types is dropped
-- and added again with the new type. TiDB ignores CHECK by default, so the
-- API's BlockType enum stays the real guard.
ALTER TABLE content_blocks DROP CHECK ck_content_blocks_type;
ALTER TABLE content_blocks ADD CONSTRAINT ck_content_blocks_type
    CHECK (block_type IN ('HEADING', 'TEXT', 'CODE', 'KEY_WORD'));
