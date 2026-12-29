package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

/**
 * The body of a published lesson, stored as JSON in published_content.content
 * (format_version 1). Order is the order of the lists, so there are no
 * positions. See PublishedBlock before changing anything here.
 */
@Schema(requiredProperties = {"sections"})
public record PublishedDocument(List<Section> sections) {

    // Publishing requires a title, so it is always present.
    @Schema(name = "PublishedSection", requiredProperties = {"id", "title", "blocks"})
    public record Section(UUID id, String title, List<PublishedBlock> blocks) {
    }
}
