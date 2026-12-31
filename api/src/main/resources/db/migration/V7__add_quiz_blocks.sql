-- ============================================
-- AbodeBase Quiz Block Tables (milestone 6)
-- ============================================

-- Quiz blocks (ADR-0019)
-- A short multiple-choice check inside a lesson. The block's own row holds
-- nothing but its ID: its questions and answers are in the tables below.
CREATE TABLE quiz_blocks (
    block_id BINARY(16) NOT NULL,

    PRIMARY KEY (block_id),

    CONSTRAINT fk_quiz_blocks_block
        FOREIGN KEY (block_id)
        REFERENCES content_blocks (id)
        ON DELETE CASCADE
);

-- Quiz questions
-- 1 to 5 per quiz block, in order. Each has a stable ID, so later features
-- (such as a learner saving a question) can refer to it. Tests have their
-- own questions, never these.
-- The question and explanation may be empty while a draft; the API requires
-- them to publish. Deleted with their block.
CREATE TABLE quiz_questions (
    id BINARY(16) NOT NULL,
    block_id BINARY(16) NOT NULL,
    display_order INT NOT NULL,
    question VARCHAR(250) NULL,
    explanation VARCHAR(500) NULL,

    PRIMARY KEY (id),
    KEY idx_quiz_questions_block_order (block_id, display_order),

    CONSTRAINT fk_quiz_questions_block
        FOREIGN KEY (block_id)
        REFERENCES quiz_blocks (block_id)
        ON DELETE CASCADE
);

-- Quiz answers
-- 2 to 4 per question, in order, exactly one of them correct. The answer may
-- be empty while a draft; the API checks all of this before publishing.
-- Deleted with their question.
CREATE TABLE quiz_answers (
    id BINARY(16) NOT NULL,
    question_id BINARY(16) NOT NULL,
    display_order INT NOT NULL,
    answer VARCHAR(200) NULL,
    correct BOOLEAN NOT NULL DEFAULT FALSE,

    PRIMARY KEY (id),
    KEY idx_quiz_answers_question_order (question_id, display_order),

    CONSTRAINT fk_quiz_answers_question
        FOREIGN KEY (question_id)
        REFERENCES quiz_questions (id)
        ON DELETE CASCADE
);

-- A CHECK can't be edited in place, so the list of block types is dropped
-- and added again with the new type. TiDB ignores CHECK by default, so the
-- API's BlockType enum stays the real guard.
ALTER TABLE content_blocks DROP CHECK ck_content_blocks_type;
ALTER TABLE content_blocks ADD CONSTRAINT ck_content_blocks_type
    CHECK (block_type IN ('HEADING', 'TEXT', 'CODE', 'KEY_WORD', 'IMAGE', 'QUIZ'));
