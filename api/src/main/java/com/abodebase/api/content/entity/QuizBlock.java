package com.abodebase.api.content.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

import com.abodebase.api.content.dto.BlockType;

/**
 * A short multiple-choice check inside a lesson (ADR-0019). Stored in
 * quiz_blocks, joined to content_blocks on block_id; its questions belong
 * to it and go with it.
 */
@Entity
@Table(name = "quiz_blocks")
@DiscriminatorValue("QUIZ")
@PrimaryKeyJoinColumn(name = "block_id")
public class QuizBlock extends ContentBlock {

    // ============================================
    // Fields
    // ============================================

    // In order. A question taken out of this list is deleted. Loaded for
    // up to 20 quizzes at a time, so a lesson's content is not one query
    // per quiz.
    @OneToMany(mappedBy = "block", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    @BatchSize(size = 20)
    private List<QuizQuestion> questions = new ArrayList<>();

    // ============================================
    // Getters
    // ============================================

    @Override
    public BlockType getType() {
        return BlockType.QUIZ;
    }

    // The list itself, so the handler can add and remove questions.
    public List<QuizQuestion> getQuestions() {
        return questions;
    }
}
