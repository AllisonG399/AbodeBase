package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

public class QuizBlockResponse extends BlockResponse {

    // In order; empty for a new quiz.
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final List<QuizQuestionResponse> questions;

    public QuizBlockResponse(UUID id, int displayOrder, List<QuizQuestionResponse> questions) {
        super(id, displayOrder);
        this.questions = questions;
    }

    @Override
    public BlockType getType() {
        return BlockType.QUIZ;
    }

    public List<QuizQuestionResponse> getQuestions() {
        return questions;
    }
}
