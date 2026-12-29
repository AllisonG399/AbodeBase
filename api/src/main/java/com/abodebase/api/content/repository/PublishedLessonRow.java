package com.abodebase.api.content.repository;

import com.abodebase.api.content.entity.PublishedContent;

import java.time.LocalDateTime;

/**
 * A published lesson as the public pages read it: the copy readers see, plus
 * the two things that live on the lesson itself. The slug is locked while
 * published, and firstPublishedAt is set once, so neither leaks a draft edit.
 */
public record PublishedLessonRow(
    String slug,
    LocalDateTime firstPublishedAt,
    PublishedContent copy
) {
}
