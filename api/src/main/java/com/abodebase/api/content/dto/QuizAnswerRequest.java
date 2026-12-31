package com.abodebase.api.content.dto;

import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * One answer to a quiz question. id names an answer the question already
 * has, so it keeps its ID; leave it out for a new answer.
 */
public class QuizAnswerRequest {

    private UUID id;

    @Size(max = 200, message = "Answer must be at most 200 characters")
    private String answer;

    private boolean correct;

    // ============================================
    // Getters and Setters
    // ============================================

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }
}
