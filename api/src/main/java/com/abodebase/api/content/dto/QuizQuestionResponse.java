package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

/**
 * One question as the editor sees it. The text may be empty while a draft.
 */
public class QuizQuestionResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final UUID id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private final String question;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private final String explanation;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final List<QuizAnswerResponse> answers;

    public QuizQuestionResponse(
        UUID id,
        String question,
        String explanation,
        List<QuizAnswerResponse> answers
    ) {
        this.id = id;
        this.question = question;
        this.explanation = explanation;
        this.answers = answers;
    }

    // ============================================
    // Getters
    // ============================================

    public UUID getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String getExplanation() {
        return explanation;
    }

    public List<QuizAnswerResponse> getAnswers() {
        return answers;
    }
}
