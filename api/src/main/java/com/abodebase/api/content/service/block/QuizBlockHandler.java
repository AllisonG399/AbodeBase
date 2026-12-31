package com.abodebase.api.content.service.block;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.PublishedBlock;
import com.abodebase.api.content.dto.QuizAnswerRequest;
import com.abodebase.api.content.dto.QuizAnswerResponse;
import com.abodebase.api.content.dto.QuizBlockRequest;
import com.abodebase.api.content.dto.QuizBlockResponse;
import com.abodebase.api.content.dto.QuizQuestionRequest;
import com.abodebase.api.content.dto.QuizQuestionResponse;
import com.abodebase.api.content.entity.QuizAnswer;
import com.abodebase.api.content.entity.QuizBlock;
import com.abodebase.api.content.entity.QuizQuestion;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

/**
 * Quiz blocks (ADR-0019). Every edit sends the whole quiz: a question or
 * answer with an ID keeps that ID, one without is new, and one left out is
 * deleted. An ID the quiz doesn't have means the page is out of date.
 */
@Component
public class QuizBlockHandler extends TypedBlockHandler<QuizBlock, QuizBlockRequest> {

    static final String QUIZ_CHANGED =
        "The quiz has changed since this page loaded. Reload it and try again.";

    public QuizBlockHandler() {
        super(QuizBlock.class, QuizBlockRequest.class);
    }

    @Override
    public BlockType type() {
        return BlockType.QUIZ;
    }

    @Override
    protected QuizBlock newBlock() {
        return new QuizBlock();
    }

    // ============================================
    // Editing
    // ============================================

    // The question and answers are one short line each, so spaces around
    // them are dropped. The explanation is kept as written.
    @Override
    protected void fill(QuizBlock block, QuizBlockRequest request) {
        Map<UUID, QuizQuestion> current = byId(block.getQuestions(), QuizQuestion::getId);
        Set<UUID> seen = new HashSet<>();
        List<QuizQuestion> questions = new ArrayList<>();

        for (QuizQuestionRequest item : request.getQuestions()) {
            QuizQuestion question = find(current, seen, item.getId());
            if (question == null) {
                question = new QuizQuestion();
                question.setBlock(block);
            }
            question.setDisplayOrder(questions.size());
            question.setQuestion(trimmed(item.getQuestion()));
            question.setExplanation(blankToNull(item.getExplanation()));
            fillAnswers(question, item.getAnswers());
            questions.add(question);
        }

        // Questions left out of the list are deleted (orphanRemoval).
        block.getQuestions().clear();
        block.getQuestions().addAll(questions);
    }

    private void fillAnswers(QuizQuestion question, List<QuizAnswerRequest> items) {
        Map<UUID, QuizAnswer> current = byId(question.getAnswers(), QuizAnswer::getId);
        Set<UUID> seen = new HashSet<>();
        List<QuizAnswer> answers = new ArrayList<>();

        for (QuizAnswerRequest item : items) {
            QuizAnswer answer = find(current, seen, item.getId());
            if (answer == null) {
                answer = new QuizAnswer();
                answer.setQuestion(question);
            }
            answer.setDisplayOrder(answers.size());
            answer.setAnswer(trimmed(item.getAnswer()));
            answer.setCorrect(item.isCorrect());
            answers.add(answer);
        }

        question.getAnswers().clear();
        question.getAnswers().addAll(answers);
    }

    // Null for a new item. An ID must be one of this quiz's own, and named
    // once, or the editor's copy is out of date.
    private static <T> T find(Map<UUID, T> current, Set<UUID> seen, UUID id) {
        if (id == null) {
            return null;
        }
        T item = current.get(id);
        if (item == null || !seen.add(id)) {
            throw new BadRequestException(QUIZ_CHANGED);
        }
        return item;
    }

    private static <T> Map<UUID, T> byId(List<T> items, Function<T, UUID> id) {
        Map<UUID, T> map = new HashMap<>();
        for (T item : items) {
            map.put(id.apply(item), item);
        }
        return map;
    }

    private static String trimmed(String value) {
        String text = blankToNull(value);
        return text == null ? null : text.trim();
    }

    // ============================================
    // Describing
    // ============================================

    @Override
    protected BlockResponse describe(QuizBlock block) {
        List<QuizQuestionResponse> questions = new ArrayList<>();
        for (QuizQuestion question : block.getQuestions()) {
            List<QuizAnswerResponse> answers = new ArrayList<>();
            for (QuizAnswer answer : question.getAnswers()) {
                answers.add(new QuizAnswerResponse(answer.getId(), answer.getAnswer(), answer.isCorrect()));
            }
            questions.add(new QuizQuestionResponse(
                question.getId(),
                question.getQuestion(),
                question.getExplanation(),
                answers
            ));
        }
        return new QuizBlockResponse(block.getId(), block.getDisplayOrder(), questions);
    }

    @Override
    protected PublishedBlock publish(QuizBlock block) {
        List<PublishedBlock.QuizQuestion> questions = new ArrayList<>();
        for (QuizQuestion question : block.getQuestions()) {
            List<PublishedBlock.QuizAnswer> answers = new ArrayList<>();
            for (QuizAnswer answer : question.getAnswers()) {
                answers.add(new PublishedBlock.QuizAnswer(answer.getId(), answer.getAnswer(), answer.isCorrect()));
            }
            questions.add(new PublishedBlock.QuizQuestion(
                question.getId(),
                question.getQuestion(),
                question.getExplanation(),
                answers
            ));
        }
        return new PublishedBlock.Quiz(block.getId(), questions);
    }

    // ============================================
    // Publishing Checks
    // ============================================

    // Read inside "Fix N things before publishing: ...", so it names the
    // first thing missing from the quiz.
    @Override
    protected String problem(QuizBlock block) {
        if (block.getQuestions().isEmpty()) {
            return "a quiz with no questions";
        }
        for (QuizQuestion question : block.getQuestions()) {
            String problem = problem(question);
            if (problem != null) {
                return problem;
            }
        }
        return null;
    }

    private String problem(QuizQuestion question) {
        if (question.getQuestion() == null) {
            return "a quiz question with no text";
        }
        if (question.getAnswers().size() < 2) {
            return "a quiz question with fewer than 2 answers";
        }
        long correct = 0;
        for (QuizAnswer answer : question.getAnswers()) {
            if (answer.getAnswer() == null) {
                return "a quiz answer with no text";
            }
            if (answer.isCorrect()) {
                correct++;
            }
        }
        if (correct == 0) {
            return "a quiz question with no correct answer";
        }
        if (correct > 1) {
            return "a quiz question with more than one correct answer";
        }
        if (question.getExplanation() == null) {
            return "a quiz question with no explanation";
        }
        return null;
    }
}
