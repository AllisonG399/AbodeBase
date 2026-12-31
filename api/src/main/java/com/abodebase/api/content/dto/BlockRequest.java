package com.abodebase.api.content.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * A block to add or edit (ADR-0017). The "type" field chooses the subclass,
 * and each subclass checks its own fields.
 *
 * Id.NAME with a fixed list means only these classes can ever be created
 * from the JSON. Never use Id.CLASS, which lets the JSON name any class.
 * A new block type adds one line to this list.
 */
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = HeadingBlockRequest.class, name = "HEADING"),
    @JsonSubTypes.Type(value = TextBlockRequest.class, name = "TEXT"),
    @JsonSubTypes.Type(value = CodeBlockRequest.class, name = "CODE"),
    @JsonSubTypes.Type(value = KeyWordBlockRequest.class, name = "KEY_WORD"),
    @JsonSubTypes.Type(value = ImageBlockRequest.class, name = "IMAGE"),
    @JsonSubTypes.Type(value = QuizBlockRequest.class, name = "QUIZ")
})
@Schema(
    oneOf = {
        HeadingBlockRequest.class,
        TextBlockRequest.class,
        CodeBlockRequest.class,
        KeyWordBlockRequest.class,
        ImageBlockRequest.class,
        QuizBlockRequest.class
    },
    discriminatorProperty = "type",
    discriminatorMapping = {
        @DiscriminatorMapping(value = "HEADING", schema = HeadingBlockRequest.class),
        @DiscriminatorMapping(value = "TEXT", schema = TextBlockRequest.class),
        @DiscriminatorMapping(value = "CODE", schema = CodeBlockRequest.class),
        @DiscriminatorMapping(value = "KEY_WORD", schema = KeyWordBlockRequest.class),
        @DiscriminatorMapping(value = "IMAGE", schema = ImageBlockRequest.class),
        @DiscriminatorMapping(value = "QUIZ", schema = QuizBlockRequest.class)
    }
)
public abstract class BlockRequest {

    // Which type this request is for, so the service can find its handler.
    @JsonIgnore
    public abstract BlockType getType();
}
