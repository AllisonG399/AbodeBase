package com.abodebase.api.content.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * One question of a quiz block. id names a question the quiz already has,
 * so it keeps its ID; leave it out for a new question.
 */
public class QuizQuestionRequest {

    private UUID id;

    @Size(max = 250, message = "Question must be at most 250 characters")
    private String question;

    @Size(max = 500, message = "Explanation must be at most 500 characters")
    private String explanation;

    @Size(max = 4, message = "A question can have at most 4 answers")
    private List<@NotNull(message = "Answer can't be empty") @Valid QuizAnswerRequest> answers =
        new ArrayList<>();

    // ============================================
    // Getters and Setters
    // ============================================

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public List<QuizAnswerRequest> getAnswers() {
        return answers;
    }

    // A missing list means no answers.
    public void setAnswers(List<QuizAnswerRequest> answers) {
        this.answers = answers == null ? new ArrayList<>() : answers;
    }
}
