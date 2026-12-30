package com.abodebase.api.content.service.image;

/**
 * What the storage service kept: its own name for the file (needed to delete
 * it), where it is, and the stored copy's size, which may be smaller than the
 * file sent (ADR-0007).
 */
public record StoredImage(String providerId, String url, int width, int height, int bytes) {
}
