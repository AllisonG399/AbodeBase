package com.abodebase.api.content.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;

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
    @JsonSubTypes.Type(value = PublishedBlock.Code.class, name = "CODE"),
    @JsonSubTypes.Type(value = PublishedBlock.KeyWord.class, name = "KEY_WORD"),
    @JsonSubTypes.Type(value = PublishedBlock.Image.class, name = "IMAGE")
})
@Schema(
    oneOf = {
        PublishedBlock.Heading.class,
        PublishedBlock.Text.class,
        PublishedBlock.Code.class,
        PublishedBlock.KeyWord.class,
        PublishedBlock.Image.class
    },
    discriminatorProperty = "type",
    discriminatorMapping = {
        @DiscriminatorMapping(value = "HEADING", schema = PublishedBlock.Heading.class),
        @DiscriminatorMapping(value = "TEXT", schema = PublishedBlock.Text.class),
        @DiscriminatorMapping(value = "CODE", schema = PublishedBlock.Code.class),
        @DiscriminatorMapping(value = "KEY_WORD", schema = PublishedBlock.KeyWord.class),
        @DiscriminatorMapping(value = "IMAGE", schema = PublishedBlock.Image.class)
    }
)
public sealed interface PublishedBlock {

    // Kept, because learners' flashcards will point to the block they came from.
    UUID id();

    // Publishing refuses empty blocks, so every field is always present.
    @Schema(name = "PublishedHeadingBlock", requiredProperties = {"id", "text"})
    record Heading(UUID id, String text) implements PublishedBlock {
    }

    @Schema(name = "PublishedTextBlock", requiredProperties = {"id", "markdown"})
    record Text(UUID id, String markdown) implements PublishedBlock {
    }

    @Schema(name = "PublishedCodeBlock", requiredProperties = {"id", "language", "code"})
    record Code(UUID id, CodeLanguage language, String code) implements PublishedBlock {
    }

    @Schema(name = "PublishedKeyWordBlock", requiredProperties = {"id", "term", "definition"})
    record KeyWord(UUID id, String term, String definition) implements PublishedBlock {
    }

    // The caption is optional, so it may be null; everything else is required
    // to publish. Width and height let the page keep the image's space while
    // it loads.
    @Schema(
        name = "PublishedImageBlock",
        requiredProperties = {"id", "imageId", "url", "width", "height", "description", "caption"}
    )
    record Image(
        UUID id,
        UUID imageId,
        String url,
        int width,
        int height,
        String description,
        @Schema(nullable = true) String caption
    ) implements PublishedBlock {
    }
}
