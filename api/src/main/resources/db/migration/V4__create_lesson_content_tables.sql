-- ============================================
-- AbodeBase Lesson Content Tables (milestone 5)
-- ============================================

-- Content sections (ADR-0004)
-- The H2 parts of a lesson or article. The title may be empty while a draft;
-- the API requires it to publish. Deleting a document deletes its sections.
CREATE TABLE content_sections (
    id BINARY(16) NOT NULL,
    document_id BINARY(16) NOT NULL,
    title VARCHAR(120) NULL,
    display_order INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    KEY idx_content_sections_document_order (document_id, display_order),

    CONSTRAINT fk_content_sections_document
        FOREIGN KEY (document_id)
        REFERENCES content_documents (id)
        ON DELETE CASCADE
);

-- Content blocks (ADR-0004, ADR-0006)
-- The shared part of every block: its section, position and type. Each type's
-- data lives in its own table (heading_blocks, text_blocks, code_blocks), so a
-- new type adds a table and only lengthens the list in ck_content_blocks_type
-- here. TiDB ignores CHECK by default, so the API's enum is the real guard.
-- The ID never changes,
-- because learners' flashcards will point to the block they came from.
-- Deleting a section deletes its blocks.
CREATE TABLE content_blocks (
    id BINARY(16) NOT NULL,
    section_id BINARY(16) NOT NULL,
    block_type VARCHAR(20) NOT NULL,
    display_order INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    KEY idx_content_blocks_section_order (section_id, display_order),

    CONSTRAINT fk_content_blocks_section
        FOREIGN KEY (section_id)
        REFERENCES content_sections (id)
        ON DELETE CASCADE,

    CONSTRAINT ck_content_blocks_type
        CHECK (block_type IN (
            'HEADING',
            'TEXT',
            'CODE'
        ))
);

-- Heading blocks (H3 inside a section)
-- The text may be empty while a draft; the API requires it to publish.
CREATE TABLE heading_blocks (
    block_id BINARY(16) NOT NULL,
    text VARCHAR(120) NULL,

    PRIMARY KEY (block_id),

    CONSTRAINT fk_heading_blocks_block
        FOREIGN KEY (block_id)
        REFERENCES content_blocks (id)
        ON DELETE CASCADE
);

-- Text blocks
-- Simple Markdown only (bold, inline code, links, lists), never HTML.
-- The API sets the length limit, so it can change without a migration.
CREATE TABLE text_blocks (
    block_id BINARY(16) NOT NULL,
    markdown TEXT NULL,

    PRIMARY KEY (block_id),

    CONSTRAINT fk_text_blocks_block
        FOREIGN KEY (block_id)
        REFERENCES content_blocks (id)
        ON DELETE CASCADE
);

-- Code blocks
-- The language list lives in the API's enum, with no CHECK here, so adding a
-- language needs no migration. The code may be empty while a draft.
CREATE TABLE code_blocks (
    block_id BINARY(16) NOT NULL,
    language VARCHAR(20) NOT NULL,
    code TEXT NULL,

    PRIMARY KEY (block_id),

    CONSTRAINT fk_code_blocks_block
        FOREIGN KEY (block_id)
        REFERENCES content_blocks (id)
        ON DELETE CASCADE
);

-- Published content (ADR-0006)
-- The read-only copy readers see, written when the admin presses "Publish
-- changes". Public pages read only this, never the block tables, which hold
-- the drafts. Title, summary and area are columns so lists can show and
-- filter them; the sections and blocks are one JSON document. When the JSON's
-- shape changes, a migration converts the stored copies and bumps
-- format_version: never rebuild them from the block tables.
-- Area is empty for articles (milestone 8).
CREATE TABLE published_content (
    document_id BINARY(16) NOT NULL,
    title VARCHAR(120) NOT NULL,
    summary VARCHAR(160) NOT NULL,
    area VARCHAR(30) NULL,
    content JSON NOT NULL,
    format_version INT NOT NULL,
    published_at TIMESTAMP NOT NULL,

    PRIMARY KEY (document_id),
    KEY idx_published_content_area (area),
    KEY idx_published_content_published_at (published_at),

    CONSTRAINT fk_published_content_document
        FOREIGN KEY (document_id)
        REFERENCES content_documents (id)
        ON DELETE CASCADE,

    CONSTRAINT ck_published_content_area
        CHECK (area IN (
            'FRONT_END',
            'BACK_END',
            'DATABASES',
            'MOBILE',
            'SOFTWARE_ENGINEERING',
            'SECURITY',
            'DEVOPS_TOOLS'
        ))
);

-- Published languages, tools and topics (ADR-0016)
-- Copied from lesson_topics (later article_topics) on publish, so public
-- filters use what was published, not what was last saved. A topic cannot
-- be deleted while a published copy uses it.
CREATE TABLE published_topics (
    document_id BINARY(16) NOT NULL,
    topic_id BINARY(16) NOT NULL,

    PRIMARY KEY (document_id, topic_id),
    KEY idx_published_topics_topic (topic_id),

    CONSTRAINT fk_published_topics_document
        FOREIGN KEY (document_id)
        REFERENCES published_content (document_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_published_topics_topic
        FOREIGN KEY (topic_id)
        REFERENCES topics (id)
);