package com.abodebase.api.content.entity;

import jakarta.persistence.*;

import java.util.UUID;

/**
 * One answer to a quiz question (ADR-0019). Publishing needs exactly one
 * correct answer per question.
 */
@Entity
@Table(name = "quiz_answers")
public class QuizAnswer {

    // ============================================
    // Fields
    // ============================================

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private QuizQuestion question;

    // Position in the question; an edit rewrites every answer's value.
    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    // May be empty while a draft; required before publishing.
    @Column(name = "answer", length = 200)
    private String answer;

    @Column(name = "correct", nullable = false)
    private boolean correct;

    // ============================================
    // Getters
    // ============================================

    public UUID getId() {
        return id;
    }

    public QuizQuestion getQuestion() {
        return question;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isCorrect() {
        return correct;
    }

    // ============================================
    // Setters
    // ============================================

    public void setQuestion(QuizQuestion question) {
        this.question = question;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }
}
