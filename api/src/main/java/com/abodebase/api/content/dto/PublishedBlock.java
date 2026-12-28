package com.abodebase.api.content.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.UUID;

/**
 * One block in the published copy of a lesson (ADR-0006, ADR-0017). This is
 * the stored format, kept apart from the editor's BlockResponse on purpose:
 * changing the editor's API must never change what is stored. A change here
 * needs a migration that converts the stored copies and bumps format_version.
 *
 * Jackson writes "type" from the names below. A new block type adds a record
 * and one line here.
 */
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = PublishedBlock.Heading.class, name = "HEADING"),
    @JsonSubTypes.Type(value = PublishedBlock.Text.class, name = "TEXT"),
    @JsonSubTypes.Type(value = PublishedBlock.Code.class, name = "CODE")
})
public sealed interface PublishedBlock {

    // Kept, because learners' flashcards will point to the block they came from.
    UUID id();

    record Heading(UUID id, String text) implements PublishedBlock {
    }

    record Text(UUID id, String markdown) implements PublishedBlock {
    }

    record Code(UUID id, CodeLanguage language, String code) implements PublishedBlock {
    }
}
