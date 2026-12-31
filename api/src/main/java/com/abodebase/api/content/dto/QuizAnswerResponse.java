package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * One answer as the editor sees it. The text may be empty while a draft.
 */
public class QuizAnswerResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final UUID id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private final String answer;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final boolean correct;

    public QuizAnswerResponse(UUID id, String answer, boolean correct) {
        this.id = id;
        this.answer = answer;
        this.correct = correct;
    }

    // ============================================
    // Getters
    // ============================================

    public UUID getId() {
        return id;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isCorrect() {
        return correct;
    }
}
