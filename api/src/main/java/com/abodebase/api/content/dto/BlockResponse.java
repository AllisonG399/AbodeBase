package com.abodebase.api.content.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * One block as the editor sees it (ADR-0017). "type" is written from
 * getType(), and the subclass adds that type's own fields.
 * A new block type adds one line to each list here.
 */
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.EXISTING_PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = HeadingBlockResponse.class, name = "HEADING"),
    @JsonSubTypes.Type(value = TextBlockResponse.class, name = "TEXT"),
    @JsonSubTypes.Type(value = CodeBlockResponse.class, name = "CODE"),
    @JsonSubTypes.Type(value = KeyWordBlockResponse.class, name = "KEY_WORD"),
    @JsonSubTypes.Type(value = ImageBlockResponse.class, name = "IMAGE"),
    @JsonSubTypes.Type(value = QuizBlockResponse.class, name = "QUIZ")
})
@Schema(
    oneOf = {
        HeadingBlockResponse.class,
        TextBlockResponse.class,
        CodeBlockResponse.class,
        KeyWordBlockResponse.class,
        ImageBlockResponse.class,
        QuizBlockResponse.class
    },
    discriminatorProperty = "type",
    discriminatorMapping = {
        @DiscriminatorMapping(value = "HEADING", schema = HeadingBlockResponse.class),
        @DiscriminatorMapping(value = "TEXT", schema = TextBlockResponse.class),
        @DiscriminatorMapping(value = "CODE", schema = CodeBlockResponse.class),
        @DiscriminatorMapping(value = "KEY_WORD", schema = KeyWordBlockResponse.class),
        @DiscriminatorMapping(value = "IMAGE", schema = ImageBlockResponse.class),
        @DiscriminatorMapping(value = "QUIZ", schema = QuizBlockResponse.class)
    }
)
public abstract class BlockResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final UUID id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final int displayOrder;

    protected BlockResponse(UUID id, int displayOrder) {
        this.id = id;
        this.displayOrder = displayOrder;
    }

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    public abstract BlockType getType();

    // ============================================
    // Getters
    // ============================================

    public UUID getId() {
        return id;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}
