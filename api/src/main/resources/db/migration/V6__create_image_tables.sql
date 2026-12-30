-- ============================================
-- AbodeBase Image Tables (milestone 6)
-- ============================================

-- Images
-- One row per file uploaded to Cloudinary (ADR-0007). Each belongs to one
-- lesson's document, so another lesson's image is "not found".
-- No cascade from the document: deleting the rows would leave the files in
-- Cloudinary, so a lesson's images are removed through the API first.
-- provider_id is the storage service's own name for the file, needed to
-- delete it; named for no one service, so another could replace Cloudinary.
-- An image is deleted only when neither the draft nor the published copy
-- uses it; created_at lets the nightly clean-up find uploads that never
-- reached a block.
CREATE TABLE images (
    id BINARY(16) NOT NULL,
    document_id BINARY(16) NOT NULL,
    provider_id VARCHAR(255) NOT NULL,
    url VARCHAR(500) NOT NULL,
    width INT NOT NULL,
    height INT NOT NULL,
    bytes INT NOT NULL,
    format VARCHAR(10) NOT NULL,
    created_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),
    UNIQUE KEY uk_images_provider_id (provider_id),
    KEY idx_images_document (document_id),
    KEY idx_images_created_at (created_at),

    -- TiDB ignores CHECK by default, so the API stays the real guard.
    CONSTRAINT ck_images_format
        CHECK (format IN ('PNG', 'JPEG', 'WEBP')),

    CONSTRAINT fk_images_document
        FOREIGN KEY (document_id)
        REFERENCES content_documents (id)
);

-- Image blocks
-- A new block starts without an image, as a new heading starts empty.
-- The image and its description are required to publish; the caption is
-- optional. The image is kept when the block goes: the API decides when
-- it is no longer used.
CREATE TABLE image_blocks (
    block_id BINARY(16) NOT NULL,
    image_id BINARY(16) NULL,
    description VARCHAR(250) NULL,
    caption VARCHAR(200) NULL,

    PRIMARY KEY (block_id),
    KEY idx_image_blocks_image (image_id),

    CONSTRAINT fk_image_blocks_block
        FOREIGN KEY (block_id)
        REFERENCES content_blocks (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_image_blocks_image
        FOREIGN KEY (image_id)
        REFERENCES images (id)
);

-- Published images
-- The images a published copy shows, recorded when it is published (as
-- published_topics is), so "is this image still used?" is a query, never a
-- search through the stored JSON. Goes with the copy.
CREATE TABLE published_images (
    document_id BINARY(16) NOT NULL,
    image_id BINARY(16) NOT NULL,

    PRIMARY KEY (document_id, image_id),
    KEY idx_published_images_image (image_id),

    CONSTRAINT fk_published_images_document
        FOREIGN KEY (document_id)
        REFERENCES published_content (document_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_published_images_image
        FOREIGN KEY (image_id)
        REFERENCES images (id)
);

-- A CHECK can't be edited in place, so the list of block types is dropped
-- and added again with the new type. TiDB ignores CHECK by default, so the
-- API's BlockType enum stays the real guard.
ALTER TABLE content_blocks DROP CHECK ck_content_blocks_type;
ALTER TABLE content_blocks ADD CONSTRAINT ck_content_blocks_type
    CHECK (block_type IN ('HEADING', 'TEXT', 'CODE', 'KEY_WORD', 'IMAGE'));
