package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.BlockLayoutRequest;
import com.abodebase.api.content.dto.BlockRequest;
import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.CodeBlockRequest;
import com.abodebase.api.content.dto.CodeBlockResponse;
import com.abodebase.api.content.dto.CodeLanguage;
import com.abodebase.api.content.dto.HeadingBlockRequest;
import com.abodebase.api.content.dto.HeadingBlockResponse;
import com.abodebase.api.content.dto.ImageBlockRequest;
import com.abodebase.api.content.dto.ImageBlockResponse;
import com.abodebase.api.content.dto.ImageFormat;
import com.abodebase.api.content.dto.KeyWordBlockRequest;
import com.abodebase.api.content.dto.KeyWordBlockResponse;
import com.abodebase.api.content.dto.LessonContentResponse;
import com.abodebase.api.content.dto.LessonRequest;
import com.abodebase.api.content.dto.QuizAnswerRequest;
import com.abodebase.api.content.dto.QuizAnswerResponse;
import com.abodebase.api.content.dto.QuizBlockRequest;
import com.abodebase.api.content.dto.QuizBlockResponse;
import com.abodebase.api.content.dto.QuizQuestionRequest;
import com.abodebase.api.content.dto.QuizQuestionResponse;
import com.abodebase.api.content.dto.SectionContentResponse;
import com.abodebase.api.content.dto.SectionLayoutRequest;
import com.abodebase.api.content.dto.SectionRequest;
import com.abodebase.api.content.dto.TextBlockRequest;
import com.abodebase.api.content.dto.TextBlockResponse;
import com.abodebase.api.content.repository.ContentBlockRepository;
import com.abodebase.api.content.service.block.BlockHandlers;
import com.abodebase.api.content.service.block.CodeBlockHandler;
import com.abodebase.api.content.service.block.HeadingBlockHandler;
import com.abodebase.api.content.service.block.KeyWordBlockHandler;
import com.abodebase.api.content.entity.Image;
import com.abodebase.api.content.repository.ImageRepository;
import com.abodebase.api.content.repository.LessonRepository;
import com.abodebase.api.content.service.block.TextBlockHandler;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

/**
 * Checks the admin's block rules against a real MySQL database. Each test
 * runs in a transaction that is rolled back, so nothing is left behind.
 *
 * Tests Include:
 * Add
 * Edit
 * Quizzes
 * Delete
 * Reorder
 * Load The Editor
 * Handlers
 */
@SpringBootTest
@Transactional
class BlockServiceTest {

    @Autowired
    private BlockService blockService;

    @Autowired
    private SectionService sectionService;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private ContentBlockRepository blockRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private EntityManager entityManager;

    // ============================================
    // Add
    // ============================================

    @Test
    void addsEachTypeAtTheEndOfTheSection() {
        UUID lessonId = lesson("adds-each-type");
        UUID sectionId = section(lessonId, "Hashing");

        BlockResponse heading = blockService.addBlock(lessonId, sectionId, heading("  Why hash  "));
        BlockResponse text = blockService.addBlock(lessonId, sectionId, text("Use a **slow** hash."));
        BlockResponse code = blockService.addBlock(
            lessonId,
            sectionId,
            code(CodeLanguage.JAVA, "    encoder.encode(password);\n")
        );

        assertThat(heading).isInstanceOf(HeadingBlockResponse.class);
        assertThat(((HeadingBlockResponse) heading).getText()).isEqualTo("Why hash");
        assertThat(heading.getDisplayOrder()).isZero();

        assertThat(((TextBlockResponse) text).getMarkdown()).isEqualTo("Use a **slow** hash.");
        assertThat(text.getDisplayOrder()).isEqualTo(1);

        // Code keeps its indentation and line breaks exactly.
        CodeBlockResponse codeBlock = (CodeBlockResponse) code;
        assertThat(codeBlock.getLanguage()).isEqualTo(CodeLanguage.JAVA);
        assertThat(codeBlock.getCode()).isEqualTo("    encoder.encode(password);\n");
        assertThat(code.getDisplayOrder()).isEqualTo(2);
    }

    @Test
    void addsAKeyWordWithItsTermTrimmed() {
        UUID lessonId = lesson("adds-key-word");
        UUID sectionId = section(lessonId, "Hashing");

        KeyWordBlockResponse keyWord = (KeyWordBlockResponse) blockService.addBlock(
            lessonId,
            sectionId,
            keyWord("  Salt  ", "Random data added to a password before hashing. ")
        );

        // The term is one line, so its spaces go; the definition is kept as written.
        assertThat(keyWord.getType()).isEqualTo(BlockType.KEY_WORD);
        assertThat(keyWord.getTerm()).isEqualTo("Salt");
        assertThat(keyWord.getDefinition()).isEqualTo("Random data added to a password before hashing. ");
        assertThat(keyWord.getDisplayOrder()).isZero();
    }

    @Test
    void blankFieldsAreStoredAsNothing() {
        UUID lessonId = lesson("blank-blocks");
        UUID sectionId = section(lessonId, "A");

        HeadingBlockResponse heading =
            (HeadingBlockResponse) blockService.addBlock(lessonId, sectionId, heading("   "));
        TextBlockResponse text =
            (TextBlockResponse) blockService.addBlock(lessonId, sectionId, text(null));
        CodeBlockResponse code =
            (CodeBlockResponse) blockService.addBlock(lessonId, sectionId, code(CodeLanguage.SQL, "  \n "));
        KeyWordBlockResponse keyWord =
            (KeyWordBlockResponse) blockService.addBlock(lessonId, sectionId, keyWord("   ", null));

        assertThat(heading.getText()).isNull();
        assertThat(text.getMarkdown()).isNull();
        assertThat(code.getCode()).isNull();
        assertThat(keyWord.getTerm()).isNull();
        assertThat(keyWord.getDefinition()).isNull();
    }

    @Test
    void addRefusesASectionFromAnotherLesson() {
        UUID lessonId = lesson("add-mine");
        UUID otherLessonId = lesson("add-theirs");
        UUID theirs = section(otherLessonId, "Theirs");

        assertThatThrownBy(() -> blockService.addBlock(lessonId, theirs, heading("Mine")))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Section not found.");
    }

    @Test
    void addRefusesAnUnknownLesson() {
        assertThatThrownBy(() -> blockService.addBlock(UUID.randomUUID(), UUID.randomUUID(), heading("Lost")))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Lesson not found.");
    }

    @Test
    void addRefusesMoreThan100BlocksInASection() {
        UUID lessonId = lesson("too-many-blocks");
        UUID sectionId = section(lessonId, "Full");
        for (int i = 0; i < 100; i++) {
            blockService.addBlock(lessonId, sectionId, text(null));
        }

        assertThatThrownBy(() -> blockService.addBlock(lessonId, sectionId, text("One more")))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("A section can have at most 100 blocks.");
    }

    // ============================================
    // Edit
    // ============================================

    @Test
    void editsABlockOfTheSameType() {
        UUID lessonId = lesson("edits-code");
        UUID sectionId = section(lessonId, "A");
        UUID blockId = blockService.addBlock(lessonId, sectionId, code(CodeLanguage.JAVA, "old")).getId();

        blockService.editBlock(lessonId, blockId, code(CodeLanguage.PYTHON, "print('new')"));
        entityManager.flush();
        entityManager.clear();

        CodeBlockResponse saved = (CodeBlockResponse) onlyBlock(lessonId);
        assertThat(saved.getId()).isEqualTo(blockId);
        assertThat(saved.getLanguage()).isEqualTo(CodeLanguage.PYTHON);
        assertThat(saved.getCode()).isEqualTo("print('new')");
    }

    @Test
    void editsAKeyWord() {
        UUID lessonId = lesson("edits-key-word");
        UUID sectionId = section(lessonId, "A");
        UUID blockId = blockService.addBlock(lessonId, sectionId, keyWord("Hash", null)).getId();

        blockService.editBlock(lessonId, blockId, keyWord("Salt", "Random data added before hashing."));
        entityManager.flush();
        entityManager.clear();

        KeyWordBlockResponse saved = (KeyWordBlockResponse) onlyBlock(lessonId);
        assertThat(saved.getId()).isEqualTo(blockId);
        assertThat(saved.getTerm()).isEqualTo("Salt");
        assertThat(saved.getDefinition()).isEqualTo("Random data added before hashing.");
    }

    @Test
    void editRefusesAnotherType() {
        UUID lessonId = lesson("edit-other-type");
        UUID sectionId = section(lessonId, "A");
        UUID blockId = blockService.addBlock(lessonId, sectionId, heading("A heading")).getId();

        assertThatThrownBy(() -> blockService.editBlock(lessonId, blockId, code(CodeLanguage.JAVA, "x")))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("A block's type can't be changed. Delete it and add a new one.");
    }

    @Test
    void editRefusesABlockFromAnotherLesson() {
        UUID lessonId = lesson("edit-mine");
        UUID otherLessonId = lesson("edit-theirs");
        UUID theirs = blockService.addBlock(
            otherLessonId,
            section(otherLessonId, "Theirs"),
            heading("Theirs")
        ).getId();

        assertThatThrownBy(() -> blockService.editBlock(lessonId, theirs, heading("Mine")))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Block not found.");
    }

    @Test
    void editRefusesAnUnknownBlock() {
        UUID lessonId = lesson("edit-unknown");

        assertThatThrownBy(() -> blockService.editBlock(lessonId, UUID.randomUUID(), heading("Lost")))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Block not found.");
    }

    // ============================================
    // Quizzes
    // ============================================

    @Test
    void addsAQuizWithItsQuestionsAndAnswersInOrder() {
        UUID lessonId = lesson("adds-quiz");
        UUID sectionId = section(lessonId, "A");

        QuizBlockResponse quiz = (QuizBlockResponse) blockService.addBlock(lessonId, sectionId, quiz(
            question(null, "  What should the database store?  ", "  A stolen hash doesn't reveal it.",
                answer(null, " The password ", false),
                answer(null, "A hash of the password", true)),
            question(null, null, null)
        ));
        entityManager.flush();
        entityManager.clear();

        QuizBlockResponse saved = (QuizBlockResponse) onlyBlock(lessonId);
        assertThat(saved.getId()).isEqualTo(quiz.getId());
        assertThat(saved.getType()).isEqualTo(BlockType.QUIZ);
        assertThat(saved.getQuestions()).hasSize(2);

        // The question and answers lose their outer spaces; the explanation is kept as written.
        QuizQuestionResponse first = saved.getQuestions().get(0);
        assertThat(first.getId()).isNotNull();
        assertThat(first.getQuestion()).isEqualTo("What should the database store?");
        assertThat(first.getExplanation()).isEqualTo("  A stolen hash doesn't reveal it.");
        assertThat(first.getAnswers())
            .extracting(QuizAnswerResponse::getAnswer, QuizAnswerResponse::isCorrect)
            .containsExactly(tuple("The password", false), tuple("A hash of the password", true));

        // A draft may hold an empty question with no answers yet.
        QuizQuestionResponse second = saved.getQuestions().get(1);
        assertThat(second.getQuestion()).isNull();
        assertThat(second.getExplanation()).isNull();
        assertThat(second.getAnswers()).isEmpty();
    }

    @Test
    void editingAQuizKeepsTheIdsItNamesAndDeletesTheRest() {
        UUID lessonId = lesson("edits-quiz");
        UUID sectionId = section(lessonId, "A");
        QuizBlockResponse quiz = (QuizBlockResponse) blockService.addBlock(lessonId, sectionId, quiz(
            question(null, "Kept", "Why",
                answer(null, "Kept answer", true),
                answer(null, "Dropped answer", false)),
            question(null, "Dropped question", null,
                answer(null, "Goes with it", false))
        ));
        QuizQuestionResponse kept = quiz.getQuestions().get(0);
        UUID keptAnswer = kept.getAnswers().get(0).getId();
        UUID droppedQuestion = quiz.getQuestions().get(1).getId();
        entityManager.flush();
        entityManager.clear();

        // A new question first, then the kept one with a new answer before its own.
        blockService.editBlock(lessonId, quiz.getId(), quiz(
            question(null, "New question", null, answer(null, "New", false)),
            question(kept.getId(), "Kept, renamed", "Why",
                answer(null, "New answer", false),
                answer(keptAnswer, "Kept answer, renamed", true))
        ));
        entityManager.flush();
        entityManager.clear();

        QuizBlockResponse saved = (QuizBlockResponse) onlyBlock(lessonId);
        assertThat(saved.getQuestions())
            .extracting(QuizQuestionResponse::getQuestion)
            .containsExactly("New question", "Kept, renamed");
        QuizQuestionResponse renamed = saved.getQuestions().get(1);
        assertThat(renamed.getId()).isEqualTo(kept.getId());
        assertThat(renamed.getAnswers())
            .extracting(QuizAnswerResponse::getAnswer)
            .containsExactly("New answer", "Kept answer, renamed");
        assertThat(renamed.getAnswers().get(1).getId()).isEqualTo(keptAnswer);

        // The question left out is gone, and its answers with it.
        assertThat(countRows("quiz_questions", "id", droppedQuestion)).isZero();
        assertThat(countRows("quiz_answers", "question_id", droppedQuestion)).isZero();
        assertThat(countRows("quiz_answers", "question_id", kept.getId())).isEqualTo(2);
    }

    @Test
    void editingAQuizRefusesAQuestionItDoesNotHave() {
        UUID lessonId = lesson("quiz-other-question");
        UUID sectionId = section(lessonId, "A");
        QuizBlockResponse mine = (QuizBlockResponse) blockService.addBlock(lessonId, sectionId, quiz(
            question(null, "Mine", null)
        ));
        QuizBlockResponse theirs = (QuizBlockResponse) blockService.addBlock(lessonId, sectionId, quiz(
            question(null, "Theirs", null, answer(null, "Their answer", false))
        ));
        UUID theirQuestion = theirs.getQuestions().get(0).getId();
        UUID theirAnswer = theirs.getQuestions().get(0).getAnswers().get(0).getId();
        UUID myQuestion = mine.getQuestions().get(0).getId();

        assertQuizRefused(lessonId, mine.getId(), quiz(question(theirQuestion, "Taken", null)));
        assertQuizRefused(lessonId, mine.getId(), quiz(
            question(myQuestion, "Mine", null, answer(theirAnswer, "Taken", false))
        ));
    }

    @Test
    void editingAQuizRefusesTheSameQuestionTwice() {
        UUID lessonId = lesson("quiz-twice");
        UUID sectionId = section(lessonId, "A");
        QuizBlockResponse quiz = (QuizBlockResponse) blockService.addBlock(lessonId, sectionId, quiz(
            question(null, "Once", null)
        ));
        UUID questionId = quiz.getQuestions().get(0).getId();

        assertQuizRefused(lessonId, quiz.getId(), quiz(
            question(questionId, "Once", null),
            question(questionId, "Twice", null)
        ));
    }

    @Test
    void deletingAQuizDeletesItsQuestionsAndAnswers() {
        UUID lessonId = lesson("deletes-quiz");
        UUID sectionId = section(lessonId, "A");
        QuizBlockResponse quiz = (QuizBlockResponse) blockService.addBlock(lessonId, sectionId, quiz(
            question(null, "Gone", null, answer(null, "Gone too", true))
        ));
        UUID questionId = quiz.getQuestions().get(0).getId();
        entityManager.flush();
        entityManager.clear();

        blockService.deleteBlock(lessonId, quiz.getId());
        entityManager.flush();

        assertThat(countRows("quiz_blocks", "block_id", quiz.getId())).isZero();
        assertThat(countRows("quiz_questions", "id", questionId)).isZero();
        assertThat(countRows("quiz_answers", "question_id", questionId)).isZero();
    }

    // ============================================
    // Delete
    // ============================================

    @Test
    void deletingABlockClosesTheGap() {
        UUID lessonId = lesson("delete-block-gap");
        UUID sectionId = section(lessonId, "A");
        blockService.addBlock(lessonId, sectionId, heading("First"));
        UUID second = blockService.addBlock(lessonId, sectionId, text("Second")).getId();
        blockService.addBlock(lessonId, sectionId, text("Third"));

        blockService.deleteBlock(lessonId, second);
        entityManager.flush();
        entityManager.clear();

        List<BlockResponse> left = blocks(lessonId);
        assertThat(left).extracting(BlockResponse::getDisplayOrder).containsExactly(0, 1);
        assertThat(((TextBlockResponse) left.get(1)).getMarkdown()).isEqualTo("Third");
        assertThat(blockRepository.findById(second)).isEmpty();

        // The next block goes straight after the last one, with no gap.
        assertThat(blockService.addBlock(lessonId, sectionId, text("Fourth")).getDisplayOrder())
            .isEqualTo(2);
    }

    @Test
    void deleteRefusesABlockFromAnotherLesson() {
        UUID lessonId = lesson("delete-block-mine");
        UUID otherLessonId = lesson("delete-block-theirs");
        UUID theirs = blockService.addBlock(
            otherLessonId,
            section(otherLessonId, "Theirs"),
            heading("Theirs")
        ).getId();

        assertThatThrownBy(() -> blockService.deleteBlock(lessonId, theirs))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Block not found.");
        assertThat(blockRepository.findById(theirs)).isPresent();
    }

    // ============================================
    // Reorder
    // ============================================

    @Test
    void reordersBlocksInsideASection() {
        UUID lessonId = lesson("reorder-inside");
        UUID sectionId = section(lessonId, "A");
        UUID first = addText(lessonId, sectionId, "First");
        UUID second = addText(lessonId, sectionId, "Second");
        UUID third = addText(lessonId, sectionId, "Third");

        LessonContentResponse result =
            blockService.reorderBlocks(lessonId, layout(sectionId, third, first, second));

        assertThat(blockIds(result.getSections().get(0))).containsExactly(third, first, second);
        assertThat(result.getSections().get(0).getBlocks())
            .extracting(BlockResponse::getDisplayOrder).containsExactly(0, 1, 2);
    }

    @Test
    void movesABlockToAnotherSectionKeepingItsId() {
        UUID lessonId = lesson("reorder-move");
        UUID from = section(lessonId, "From");
        UUID to = section(lessonId, "To");
        UUID stays = addText(lessonId, from, "Stays");
        UUID moves = addText(lessonId, from, "Moves");
        UUID already = addText(lessonId, to, "Already there");

        blockService.reorderBlocks(
            lessonId,
            layout(List.of(from), List.of(stays), List.of(to), List.of(moves, already))
        );
        entityManager.flush();
        entityManager.clear();

        LessonContentResponse content = blockService.getContent(lessonId);
        assertThat(blockIds(content.getSections().get(0))).containsExactly(stays);
        assertThat(blockIds(content.getSections().get(1))).containsExactly(moves, already);
        assertThat(blockRepository.findById(moves).orElseThrow().getSection().getId()).isEqualTo(to);
    }

    @Test
    void aSectionCanBeLeftEmpty() {
        UUID lessonId = lesson("reorder-empty");
        UUID from = section(lessonId, "From");
        UUID to = section(lessonId, "To");
        UUID only = addText(lessonId, from, "Only");

        LessonContentResponse result = blockService.reorderBlocks(
            lessonId,
            layout(List.of(from), List.of(), List.of(to), List.of(only))
        );

        assertThat(result.getSections().get(0).getBlocks()).isEmpty();
        assertThat(blockIds(result.getSections().get(1))).containsExactly(only);
    }

    @Test
    void reorderRefusesAMissingBlock() {
        UUID lessonId = lesson("layout-missing-block");
        UUID sectionId = section(lessonId, "A");
        UUID first = addText(lessonId, sectionId, "First");
        addText(lessonId, sectionId, "Second");

        assertLayoutRefused(lessonId, layout(sectionId, first));
    }

    @Test
    void reorderRefusesARepeatedBlock() {
        UUID lessonId = lesson("layout-repeated-block");
        UUID from = section(lessonId, "From");
        UUID to = section(lessonId, "To");
        UUID first = addText(lessonId, from, "First");
        UUID second = addText(lessonId, from, "Second");

        // The same block in two sections: every ID is there, but one twice.
        assertLayoutRefused(
            lessonId,
            layout(List.of(from), List.of(first, second), List.of(to), List.of(first))
        );
    }

    @Test
    void reorderRefusesABlockFromAnotherLesson() {
        UUID lessonId = lesson("layout-mine");
        UUID otherLessonId = lesson("layout-theirs");
        UUID sectionId = section(lessonId, "A");
        UUID mine = addText(lessonId, sectionId, "Mine");
        UUID theirs = addText(otherLessonId, section(otherLessonId, "Theirs"), "Theirs");

        assertLayoutRefused(lessonId, layout(sectionId, mine, theirs));
    }

    @Test
    void reorderRefusesAMissingSection() {
        UUID lessonId = lesson("layout-missing-section");
        UUID from = section(lessonId, "From");
        section(lessonId, "Left out");
        UUID only = addText(lessonId, from, "Only");

        assertLayoutRefused(lessonId, layout(from, only));
    }

    @Test
    void reorderRefusesASectionFromAnotherLesson() {
        UUID lessonId = lesson("layout-section-mine");
        UUID otherLessonId = lesson("layout-section-theirs");
        UUID sectionId = section(lessonId, "A");
        UUID only = addText(lessonId, sectionId, "Only");
        UUID theirs = section(otherLessonId, "Theirs");

        assertLayoutRefused(
            lessonId,
            layout(List.of(sectionId), List.of(only), List.of(theirs), List.of())
        );
    }

    @Test
    void aRefusedLayoutChangesNothing() {
        UUID lessonId = lesson("layout-unchanged");
        UUID sectionId = section(lessonId, "A");
        UUID first = addText(lessonId, sectionId, "First");
        UUID second = addText(lessonId, sectionId, "Second");

        assertLayoutRefused(lessonId, layout(sectionId, second, first, first));
        entityManager.flush();
        entityManager.clear();

        assertThat(blockIds(blockService.getContent(lessonId).getSections().get(0)))
            .containsExactly(first, second);
    }

    // ============================================
    // Load The Editor
    // ============================================

    @Test
    void loadsSectionsAndBlocksInOrder() {
        UUID lessonId = lesson("loads-content");
        UUID first = section(lessonId, "First");
        UUID empty = section(lessonId, "Empty");
        UUID third = section(lessonId, "Third");

        // Added out of section order, to show blocks are grouped by section.
        blockService.addBlock(lessonId, third, code(CodeLanguage.BASH, "ls"));
        blockService.addBlock(lessonId, first, heading("A"));
        blockService.addBlock(lessonId, first, text("B"));
        entityManager.flush();
        entityManager.clear();

        LessonContentResponse content = blockService.getContent(lessonId);

        assertThat(content.getSections()).extracting(s -> s.getId())
            .containsExactly(first, empty, third);
        assertThat(content.getSections().get(0).getBlocks())
            .hasExactlyElementsOfTypes(HeadingBlockResponse.class, TextBlockResponse.class);
        assertThat(content.getSections().get(1).getBlocks()).isEmpty();
        assertThat(content.getSections().get(2).getBlocks())
            .hasExactlyElementsOfTypes(CodeBlockResponse.class);
    }

    @Test
    void loadingShowsOnlyThisLessonsContent() {
        UUID lessonId = lesson("loads-mine");
        UUID otherLessonId = lesson("loads-theirs");
        blockService.addBlock(otherLessonId, section(otherLessonId, "Theirs"), heading("Theirs"));

        assertThat(blockService.getContent(lessonId).getSections()).isEmpty();
    }

    @Test
    void loadingRefusesAnUnknownLesson() {
        assertThatThrownBy(() -> blockService.getContent(UUID.randomUUID()))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Lesson not found.");
    }

    // ============================================
    // Images
    // ============================================

    @Test
    void addsAnImageWithItsDescriptionAndCaption() {
        UUID lessonId = lesson("adds-image");
        UUID sectionId = section(lessonId, "Hashing");
        Image image = saveImage(lessonId, "adds-image");

        ImageBlockResponse block = (ImageBlockResponse) blockService.addBlock(
            lessonId,
            sectionId,
            image(image.getId(), "A diagram of a password and its salt. ", "Salt makes each hash different.")
        );

        assertThat(block.getType()).isEqualTo(BlockType.IMAGE);
        assertThat(block.getImage().getId()).isEqualTo(image.getId());
        assertThat(block.getImage().getUrl()).isEqualTo(image.getUrl());
        assertThat(block.getImage().getWidth()).isEqualTo(1600);
        assertThat(block.getImage().getHeight()).isEqualTo(900);
        // Both kept as written.
        assertThat(block.getDescription()).isEqualTo("A diagram of a password and its salt. ");
        assertThat(block.getCaption()).isEqualTo("Salt makes each hash different.");

        entityManager.flush();
        entityManager.clear();

        // And read back the same way with the lesson's content.
        ImageBlockResponse loaded = (ImageBlockResponse) onlyBlock(lessonId);
        assertThat(loaded.getImage().getId()).isEqualTo(image.getId());
        assertThat(loaded.getDescription()).isEqualTo("A diagram of a password and its salt. ");
    }

    @Test
    void anImageBlockCanStartEmpty() {
        UUID lessonId = lesson("empty-image");
        UUID sectionId = section(lessonId, "Hashing");

        ImageBlockResponse block =
            (ImageBlockResponse) blockService.addBlock(lessonId, sectionId, image(null, "  ", ""));

        assertThat(block.getImage()).isNull();
        assertThat(block.getDescription()).isNull();
        assertThat(block.getCaption()).isNull();
    }

    @Test
    void addRefusesAnImageFromAnotherLesson() {
        UUID lessonId = lesson("image-own");
        UUID sectionId = section(lessonId, "Hashing");
        Image othersImage = saveImage(lesson("image-other"), "image-other");

        assertThatThrownBy(() -> blockService.addBlock(lessonId, sectionId, image(othersImage.getId(), null, null)))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Image not found.");
        assertThat(blockRepository.countBySectionId(sectionId)).isZero();
    }

    @Test
    void editSwapsTheImageAndKeepsTheOldOne() {
        UUID lessonId = lesson("swap-image");
        UUID sectionId = section(lessonId, "Hashing");
        Image first = saveImage(lessonId, "swap-first");
        Image second = saveImage(lessonId, "swap-second");
        UUID blockId = blockService.addBlock(lessonId, sectionId, image(first.getId(), "Old", null)).getId();

        ImageBlockResponse edited = (ImageBlockResponse) blockService.editBlock(
            lessonId,
            blockId,
            image(second.getId(), "New", "A caption")
        );

        assertThat(edited.getImage().getId()).isEqualTo(second.getId());
        assertThat(edited.getDescription()).isEqualTo("New");
        assertThat(edited.getCaption()).isEqualTo("A caption");
        // Deleting images no longer used is the API's own step, not the edit's.
        assertThat(imageRepository.findById(first.getId())).isPresent();
    }

    @Test
    void editRefusesAnImageFromAnotherLesson() {
        UUID lessonId = lesson("edit-image-own");
        UUID sectionId = section(lessonId, "Hashing");
        Image own = saveImage(lessonId, "edit-own");
        Image othersImage = saveImage(lesson("edit-image-other"), "edit-other");
        UUID blockId = blockService.addBlock(lessonId, sectionId, image(own.getId(), "Mine", null)).getId();

        assertThatThrownBy(() -> blockService.editBlock(lessonId, blockId, image(othersImage.getId(), "Theirs", null)))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Image not found.");
    }

    // ============================================
    // Handlers
    // ============================================

    @Test
    void aBlockTypeWithoutAHandlerStopsTheStart() {
        assertThatThrownBy(() -> new BlockHandlers(
            List.of(new HeadingBlockHandler(), new TextBlockHandler())
        ))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("No handler for block type CODE");
    }

    @Test
    void twoHandlersForOneTypeStopTheStart() {
        assertThatThrownBy(() -> new BlockHandlers(
            List.of(
                new HeadingBlockHandler(),
                new TextBlockHandler(),
                new CodeBlockHandler(),
                new KeyWordBlockHandler(),
                new TextBlockHandler()
            )
        ))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Two handlers for block type TEXT");
    }

    // ============================================
    // Helpers
    // ============================================

    private UUID lesson(String slug) {
        LessonRequest request = new LessonRequest();
        request.setTitle("Blocks test");
        request.setSlug("block-test-" + slug);
        return lessonService.createLesson(request).getId();
    }

    private UUID section(UUID lessonId, String title) {
        SectionRequest request = new SectionRequest();
        request.setTitle(title);
        return sectionService.addSection(lessonId, request).getId();
    }

    private BlockRequest heading(String text) {
        HeadingBlockRequest request = new HeadingBlockRequest();
        request.setText(text);
        return request;
    }

    private BlockRequest text(String markdown) {
        TextBlockRequest request = new TextBlockRequest();
        request.setMarkdown(markdown);
        return request;
    }

    private BlockRequest code(CodeLanguage language, String code) {
        CodeBlockRequest request = new CodeBlockRequest();
        request.setLanguage(language);
        request.setCode(code);
        return request;
    }

    private BlockRequest keyWord(String term, String definition) {
        KeyWordBlockRequest request = new KeyWordBlockRequest();
        request.setTerm(term);
        request.setDefinition(definition);
        return request;
    }

    private BlockRequest quiz(QuizQuestionRequest... questions) {
        QuizBlockRequest request = new QuizBlockRequest();
        request.setQuestions(List.of(questions));
        return request;
    }

    private QuizQuestionRequest question(
        UUID id,
        String question,
        String explanation,
        QuizAnswerRequest... answers
    ) {
        QuizQuestionRequest request = new QuizQuestionRequest();
        request.setId(id);
        request.setQuestion(question);
        request.setExplanation(explanation);
        request.setAnswers(List.of(answers));
        return request;
    }

    private QuizAnswerRequest answer(UUID id, String answer, boolean correct) {
        QuizAnswerRequest request = new QuizAnswerRequest();
        request.setId(id);
        request.setAnswer(answer);
        request.setCorrect(correct);
        return request;
    }

    private void assertQuizRefused(UUID lessonId, UUID blockId, BlockRequest request) {
        assertThatThrownBy(() -> blockService.editBlock(lessonId, blockId, request))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("The quiz has changed since this page loaded. Reload it and try again.");
    }

    // The table and column names are fixed in this file, never typed by a user.
    private long countRows(String table, String column, UUID id) {
        Number count = (Number) entityManager
            .createNativeQuery("SELECT COUNT(*) FROM " + table + " WHERE " + column + " = :id")
            .setParameter("id", id)
            .getSingleResult();
        return count.longValue();
    }

    private BlockRequest image(UUID imageId, String description, String caption) {
        ImageBlockRequest request = new ImageBlockRequest();
        request.setImageId(imageId);
        request.setDescription(description);
        request.setCaption(caption);
        return request;
    }

    // An image as if uploaded to the lesson; the upload itself is tested on its own.
    private Image saveImage(UUID lessonId, String name) {
        UUID documentId = lessonRepository.findById(lessonId).orElseThrow().getDocument().getId();
        return imageRepository.save(new Image(
            documentId,
            "test/" + name + "-" + UUID.randomUUID(),
            "https://res.cloudinary.com/demo/image/upload/" + name + ".webp",
            1600,
            900,
            245_000,
            ImageFormat.WEBP
        ));
    }

    private UUID addText(UUID lessonId, UUID sectionId, String markdown) {
        return blockService.addBlock(lessonId, sectionId, text(markdown)).getId();
    }

    // One section and its blocks.
    private BlockLayoutRequest layout(UUID sectionId, UUID... blockIds) {
        return layout(List.of(sectionId), List.of(blockIds));
    }

    // Pairs of arguments: a one-item list with a section ID, then its block IDs.
    private BlockLayoutRequest layout(List<?>... sectionsAndBlocks) {
        List<SectionLayoutRequest> sections = new ArrayList<>();
        for (int i = 0; i < sectionsAndBlocks.length; i += 2) {
            SectionLayoutRequest section = new SectionLayoutRequest();
            section.setSectionId((UUID) sectionsAndBlocks[i].get(0));
            List<UUID> blockIds = new ArrayList<>();
            for (Object id : sectionsAndBlocks[i + 1]) {
                blockIds.add((UUID) id);
            }
            section.setBlockIds(blockIds);
            sections.add(section);
        }
        BlockLayoutRequest request = new BlockLayoutRequest();
        request.setSections(sections);
        return request;
    }

    private static List<UUID> blockIds(SectionContentResponse section) {
        return section.getBlocks().stream().map(BlockResponse::getId).toList();
    }

    private void assertLayoutRefused(UUID lessonId, BlockLayoutRequest request) {
        assertThatThrownBy(() -> blockService.reorderBlocks(lessonId, request))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("The lesson has changed since this page loaded. Reload it and try again.");
    }

    // The blocks of the lesson's first section.
    private List<BlockResponse> blocks(UUID lessonId) {
        return blockService.getContent(lessonId).getSections().get(0).getBlocks();
    }

    private BlockResponse onlyBlock(UUID lessonId) {
        List<BlockResponse> blocks = blocks(lessonId);
        assertThat(blocks).hasSize(1);
        return blocks.get(0);
    }
}
