package com.abodebase.api.content.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * A quiz block (ADR-0019): its questions in order, each with its answers.
 * The whole quiz is sent with every edit. Everything may be empty while a
 * draft; publishing needs 1 to 5 questions, each filled in, with 2 to 4
 * answers, exactly one correct, and an explanation.
 */
public class QuizBlockRequest extends BlockRequest {

    @Size(max = 5, message = "A quiz can have at most 5 questions")
    private List<@NotNull(message = "Question can't be empty") @Valid QuizQuestionRequest> questions =
        new ArrayList<>();

    @Override
    public BlockType getType() {
        return BlockType.QUIZ;
    }

    // ============================================
    // Getters and Setters
    // ============================================

    public List<QuizQuestionRequest> getQuestions() {
        return questions;
    }

    // A missing list means no questions.
    public void setQuestions(List<QuizQuestionRequest> questions) {
        this.questions = questions == null ? new ArrayList<>() : questions;
    }
}
