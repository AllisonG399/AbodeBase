package com.abodebase.api.content.dto;

/**
 * Draft, published or archived. A value the API sends and receives, so it
 * lives with the DTOs; the Lesson entity stores it.
 */
public enum LessonStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED
}
