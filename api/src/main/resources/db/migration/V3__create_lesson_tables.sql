-- ============================================
-- AbodeBase Lesson Tables (milestone 4)
-- ============================================

-- Content documents (ADR-0004)
-- Each lesson, and later each article, owns one document. Its sections and
-- blocks arrive with the lesson editor in milestone 5.
CREATE TABLE content_documents (
    id BINARY(16) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id)
);

-- Lessons (ADR-0001, ADR-0015)
-- A lesson stands on its own: no module_id or display_order here.
-- Summary and area may be empty while a draft; the API requires them to publish.
CREATE TABLE lessons (
    id BINARY(16) NOT NULL,
    document_id BINARY(16) NOT NULL,
    title VARCHAR(120) NOT NULL,
    slug VARCHAR(80) NOT NULL,
    summary VARCHAR(160) NULL,
    area VARCHAR(30) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    published_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_lessons_slug (slug),
    UNIQUE KEY uk_lessons_document (document_id),
    KEY idx_lessons_status_published (status, published_at),
    KEY idx_lessons_area (area),

    CONSTRAINT fk_lessons_document
        FOREIGN KEY (document_id)
        REFERENCES content_documents (id),

    CONSTRAINT ck_lessons_status
        CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),

    CONSTRAINT ck_lessons_area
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

-- Topics: one shared list of languages, tools and topics (ADR-0016)
-- The unique slug also stops "JavaScript" and "javascript" both being stored,
-- whatever collation the database uses.
CREATE TABLE topics (
    id BINARY(16) NOT NULL,
    name VARCHAR(40) NOT NULL,
    slug VARCHAR(60) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_topics_name (name),
    UNIQUE KEY uk_topics_slug (slug)
);

-- Lesson-to-topic relationship (at most 5 per lesson, checked by the API)
CREATE TABLE lesson_topics (
    lesson_id BINARY(16) NOT NULL,
    topic_id BINARY(16) NOT NULL,

    PRIMARY KEY (lesson_id, topic_id),
    KEY idx_lesson_topics_topic (topic_id),

    CONSTRAINT fk_lesson_topics_lesson
        FOREIGN KEY (lesson_id)
        REFERENCES lessons (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_lesson_topics_topic
        FOREIGN KEY (topic_id)
        REFERENCES topics (id)
);
