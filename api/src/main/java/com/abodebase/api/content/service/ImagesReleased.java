package com.abodebase.api.content.service;

import java.util.Set;
import java.util.UUID;

/**
 * Images a change stopped using: a swapped picture, a deleted block or
 * section, or a published copy that dropped or lost them. Once that change
 * is saved, ImageCleanupService deletes the ones nothing else uses.
 */
public record ImagesReleased(Set<UUID> imageIds) {
}
