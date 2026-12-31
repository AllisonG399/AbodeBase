package com.abodebase.api.content.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * One question of a quiz block, with its answers (ADR-0019). Its ID never
 * changes while it stays in the quiz, so later features can point to it.
 */
@Entity
@Table(name = "quiz_questions")
public class QuizQuestion {

    // ============================================
    // Fields
    // ============================================

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "block_id", nullable = false)
    private QuizBlock block;

    // Position in the quiz; an edit rewrites every question's value.
    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    // Both may be empty while a draft; required before publishing.
    @Column(name = "question", length = 250)
    private String question;

    // Shown once the reader picks the correct answer.
    @Column(name = "explanation", length = 500)
    private String explanation;

    // In order. An answer taken out of this list is deleted.
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    @BatchSize(size = 20)
    private List<QuizAnswer> answers = new ArrayList<>();

    // ============================================
    // Getters
    // ============================================

    public UUID getId() {
        return id;
    }

    public QuizBlock getBlock() {
        return block;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public String getQuestion() {
        return question;
    }

    public String getExplanation() {
        return explanation;
    }

    // The list itself, so the handler can add and remove answers.
    public List<QuizAnswer> getAnswers() {
        return answers;
    }

    // ============================================
    // Setters
    // ============================================

    public void setBlock(QuizBlock block) {
        this.block = block;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}
