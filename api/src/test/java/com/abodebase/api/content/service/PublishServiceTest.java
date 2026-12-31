package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.AdminLessonResponse;
import com.abodebase.api.content.dto.Area;
import com.abodebase.api.content.dto.BlockRequest;
import com.abodebase.api.content.dto.CodeBlockRequest;
import com.abodebase.api.content.dto.CodeLanguage;
import com.abodebase.api.content.dto.HeadingBlockRequest;
import com.abodebase.api.content.dto.ImageBlockRequest;
import com.abodebase.api.content.dto.ImageFormat;
import com.abodebase.api.content.dto.KeyWordBlockRequest;
import com.abodebase.api.content.dto.LessonRequest;
import com.abodebase.api.content.dto.LessonStatus;
import com.abodebase.api.content.dto.PublishedBlock;
import com.abodebase.api.content.dto.PublishedDocument;
import com.abodebase.api.content.dto.QuizAnswerRequest;
import com.abodebase.api.content.dto.QuizBlockRequest;
import com.abodebase.api.content.dto.QuizBlockResponse;
import com.abodebase.api.content.dto.QuizQuestionRequest;
import com.abodebase.api.content.dto.QuizQuestionResponse;
import com.abodebase.api.content.dto.SectionRequest;
import com.abodebase.api.content.dto.TextBlockRequest;
import com.abodebase.api.content.entity.Image;
import com.abodebase.api.content.entity.PublishedContent;
import com.abodebase.api.content.entity.Topic;
import com.abodebase.api.content.repository.ImageRepository;
import com.abodebase.api.content.repository.LessonRepository;
import com.abodebase.api.content.repository.PublishedContentRepository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Checks publishing against a real MySQL database: the checks before
 * publishing, the copy readers see, and that draft edits stay hidden until
 * "Publish changes" (ADR-0006). Each test is rolled back afterwards.
 *
 * Tests Include:
 * Publish
 * Checks Before Publishing
 * Unpublished Edits Stay Hidden
 * Taking A Lesson Off The Site
 */
@SpringBootTest
@Transactional
class PublishServiceTest {

    @Autowired
    private PublishService publishService;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private SectionService sectionService;

    @Autowired
    private BlockService blockService;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private PublishedContentRepository publishedRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EntityManager entityManager;

    // ============================================
    // Publish
    // ============================================

    @Test
    void publishingADraftSavesTheCopyReadersSee() {
        UUID lessonId = readyLesson("publish-copy", List.of("Java", "BCrypt"));
        UUID first = section(lessonId, "Why hash");
        UUID heading = block(lessonId, first, heading("Slow on purpose"));
        UUID text = block(lessonId, first, text("Use a **slow** hash."));
        UUID second = section(lessonId, "In code");
        UUID code = block(lessonId, second, code(CodeLanguage.JAVA, "encoder.encode(password);"));

        AdminLessonResponse published = publishService.publish(lessonId);
        flushAndClear();

        assertThat(published.getStatus()).isEqualTo(LessonStatus.PUBLISHED);
        assertThat(published.getPublishedAt()).isNotNull();

        PublishedContent copy = copyOf(lessonId).orElseThrow();
        assertThat(copy.getTitle()).isEqualTo("Hashing passwords");
        assertThat(copy.getSummary()).isEqualTo("Store a hash, never the password.");
        assertThat(copy.getArea()).isEqualTo(Area.SECURITY);
        assertThat(copy.getFormatVersion()).isEqualTo(1);
        assertThat(copy.getTopics()).extracting(Topic::getName).containsExactlyInAnyOrder("Java", "BCrypt");

        // The body reads back as the same sections and blocks, IDs included.
        PublishedDocument document = documentOf(copy);
        assertThat(document.sections()).extracting(PublishedDocument.Section::id)
            .containsExactly(first, second);
        assertThat(document.sections().get(0).title()).isEqualTo("Why hash");
        assertThat(document.sections().get(0).blocks()).containsExactly(
            new PublishedBlock.Heading(heading, "Slow on purpose"),
            new PublishedBlock.Text(text, "Use a **slow** hash.")
        );
        assertThat(document.sections().get(1).blocks()).containsExactly(
            new PublishedBlock.Code(code, CodeLanguage.JAVA, "encoder.encode(password);")
        );
    }

    @Test
    void eachBlockIsStoredWithItsType() {
        UUID lessonId = readyLesson("publish-types", List.of());
        UUID sectionId = section(lessonId, "A");
        block(lessonId, sectionId, heading("H"));
        block(lessonId, sectionId, code(CodeLanguage.SQL, "SELECT 1;"));

        publishService.publish(lessonId);
        flushAndClear();

        // The stored JSON uses the same "type" names as the API (ADR-0017).
        String json = copyOf(lessonId).orElseThrow().getContent().replace(" ", "");
        assertThat(json).contains("\"type\":\"HEADING\"").contains("\"type\":\"CODE\"");
        assertThat(json).doesNotContain("displayOrder");
    }

    @Test
    void aKeyWordIsCopiedWithItsTermAndDefinition() {
        UUID lessonId = readyLesson("publish-key-word", List.of());
        UUID sectionId = section(lessonId, "A");
        UUID heading = block(lessonId, sectionId, heading("Why salt"));
        UUID keyWord = block(lessonId, sectionId, keyWord("Salt", "Random data added before hashing."));

        publishService.publish(lessonId);
        flushAndClear();

        PublishedDocument document = documentOf(copyOf(lessonId).orElseThrow());
        assertThat(document.sections().get(0).blocks()).containsExactly(
            new PublishedBlock.Heading(heading, "Why salt"),
            new PublishedBlock.KeyWord(keyWord, "Salt", "Random data added before hashing.")
        );
        String json = copyOf(lessonId).orElseThrow().getContent().replace(" ", "");
        assertThat(json).contains("\"type\":\"KEY_WORD\"");
    }

    @Test
    void aQuizIsCopiedWithItsAnswersExplanationsAndIds() {
        UUID lessonId = readyLesson("publish-quiz", List.of());
        UUID sectionId = section(lessonId, "A");
        QuizBlockResponse quiz = (QuizBlockResponse) blockService.addBlock(lessonId, sectionId, quiz(
            question("What should the database store?", "A stolen hash doesn't reveal the password.",
                answer("The password", false),
                answer("A hash of the password", true))
        ));
        QuizQuestionResponse question = quiz.getQuestions().get(0);

        publishService.publish(lessonId);
        flushAndClear();

        PublishedDocument document = documentOf(copyOf(lessonId).orElseThrow());
        assertThat(document.sections().get(0).blocks()).containsExactly(
            new PublishedBlock.Quiz(quiz.getId(), List.of(new PublishedBlock.QuizQuestion(
                question.getId(),
                "What should the database store?",
                "A stolen hash doesn't reveal the password.",
                List.of(
                    new PublishedBlock.QuizAnswer(question.getAnswers().get(0).getId(), "The password", false),
                    new PublishedBlock.QuizAnswer(
                        question.getAnswers().get(1).getId(),
                        "A hash of the password",
                        true
                    )
                )
            )))
        );
        String json = copyOf(lessonId).orElseThrow().getContent().replace(" ", "");
        assertThat(json).contains("\"type\":\"QUIZ\"").doesNotContain("displayOrder");
    }

    @Test
    void publishingChangesKeepsTheFirstPublishDate() {
        UUID lessonId = lessonWithContent("publish-dates");

        publishService.publish(lessonId);
        // Read back from the database, which keeps whole seconds, so both sides compare alike.
        flushAndClear();
        LocalDateTime first = lessonService.getLesson(lessonId).getPublishedAt();
        LocalDateTime firstCopy = copyOf(lessonId).orElseThrow().getPublishedAt();

        publishService.publish(lessonId);
        flushAndClear();

        // The lesson keeps its first date ("Newest"); the copy shows the latest ("Updated").
        assertThat(lessonService.getLesson(lessonId).getPublishedAt()).isEqualTo(first);
        assertThat(copyOf(lessonId).orElseThrow().getPublishedAt()).isAfterOrEqualTo(firstCopy);
    }

    @Test
    void publishingAgainReplacesTheCopy() {
        UUID lessonId = lessonWithContent("publish-replaces");
        publishService.publish(lessonId);

        publishService.publish(lessonId);
        flushAndClear();

        assertThat(publishedRepository.findAll())
            .filteredOn(copy -> copy.getDocumentId().equals(documentIdOf(lessonId)))
            .hasSize(1);
    }

    // ============================================
    // Checks Before Publishing
    // ============================================

    @Test
    void publishingListsMissingDetails() {
        UUID lessonId = lessonService.createLesson(lessonRequest("bare-lesson", null, null, List.of())).getId();

        assertNotPublished(
            lessonId,
            "Fix 3 things before publishing: add an \"In short\" sentence; choose an area; add a section."
        );
    }

    @Test
    void publishingNamesEachSectionsProblems() {
        UUID lessonId = readyLesson("publish-section-problems", List.of());
        UUID first = section(lessonId, null);
        block(lessonId, first, heading("Fine"));
        section(lessonId, "Empty");
        UUID third = section(lessonId, "Unfinished");
        block(lessonId, third, heading(null));
        block(lessonId, third, text(null));
        block(lessonId, third, code(CodeLanguage.JAVA, null));

        assertNotPublished(
            lessonId,
            "Fix 5 things before publishing: section 1 needs a title; section 2 has no blocks; "
                + "section 3 has an empty heading; section 3 has an empty text block; "
                + "section 3 has an empty code block."
        );
    }

    @Test
    void anImageIsCopiedWithItsDetailsAndRecordedWithTheCopy() {
        UUID lessonId = readyLesson("publish-image", List.of());
        UUID sectionId = section(lessonId, "A");
        Image image = saveImage(lessonId, "publish-image");
        UUID block = block(lessonId, sectionId, image(image.getId(), "A salted hash.", null));

        publishService.publish(lessonId);
        flushAndClear();

        PublishedContent copy = copyOf(lessonId).orElseThrow();
        assertThat(documentOf(copy).sections().get(0).blocks()).containsExactly(
            new PublishedBlock.Image(block, image.getId(), image.getUrl(), 1600, 900, "A salted hash.", null)
        );
        assertThat(copy.getContent().replace(" ", "")).contains("\"type\":\"IMAGE\"");
        assertThat(copy.getImages()).extracting(Image::getId).containsExactly(image.getId());
    }

    @Test
    void publishingNamesWhatAnImageIsMissing() {
        UUID lessonId = readyLesson("publish-image-problems", List.of());
        UUID sectionId = section(lessonId, "Pictures");
        block(lessonId, sectionId, image(null, "A salted hash.", null));
        block(lessonId, sectionId, image(saveImage(lessonId, "no-description").getId(), null, "A caption"));

        assertNotPublished(
            lessonId,
            "Fix 2 things before publishing: section 1 has an image block with no image; "
                + "section 1 has an image with no description."
        );
    }

    @Test
    void aSwappedImageStaysInTheCopyUntilChangesArePublished() {
        UUID lessonId = readyLesson("publish-image-swap", List.of());
        UUID sectionId = section(lessonId, "A");
        Image first = saveImage(lessonId, "swap-first");
        Image second = saveImage(lessonId, "swap-second");
        UUID block = block(lessonId, sectionId, image(first.getId(), "First", null));
        publishService.publish(lessonId);

        blockService.editBlock(lessonId, block, image(second.getId(), "Second", null));
        flushAndClear();

        // Readers still see the first image, so the copy still records it.
        assertThat(copyOf(lessonId).orElseThrow().getImages())
            .extracting(Image::getId)
            .containsExactly(first.getId());

        publishService.publish(lessonId);
        flushAndClear();

        assertThat(copyOf(lessonId).orElseThrow().getImages())
            .extracting(Image::getId)
            .containsExactly(second.getId());
    }

    @Test
    void unpublishingKeepsTheImagesTheDraftUses() {
        UUID lessonId = readyLesson("unpublish-image", List.of());
        Image image = saveImage(lessonId, "unpublish-image");
        block(lessonId, section(lessonId, "A"), image(image.getId(), "A salted hash.", null));
        publishService.publish(lessonId);

        lessonService.changeStatus(lessonId, LessonStatus.DRAFT);
        flushAndClear();

        assertThat(copyOf(lessonId)).isEmpty();
        assertThat(imageRepository.findById(image.getId())).isPresent();
    }

    @Test
    void publishingNamesWhatAKeyWordIsMissing() {
        UUID lessonId = readyLesson("publish-key-word-problems", List.of());
        UUID sectionId = section(lessonId, "Words");
        block(lessonId, sectionId, keyWord(null, null));
        block(lessonId, sectionId, keyWord(null, "Random data added before hashing."));
        block(lessonId, sectionId, keyWord("Salt", null));

        assertNotPublished(
            lessonId,
            "Fix 3 things before publishing: section 1 has an empty key word; "
                + "section 1 has a key word with no term; section 1 has a key word with no definition."
        );
    }

    @Test
    void publishingNamesWhatAQuizIsMissing() {
        UUID lessonId = readyLesson("publish-quiz-problems", List.of());
        UUID sectionId = section(lessonId, "Quizzes");
        block(lessonId, sectionId, quiz());
        block(lessonId, sectionId, quiz(question(null, "Why", answer("Yes", true), answer("No", false))));
        block(lessonId, sectionId, quiz(question("One answer?", "Why", answer("Yes", true))));
        block(lessonId, sectionId, quiz(question("Blank answer?", "Why", answer("Yes", true), answer(" ", false))));
        block(lessonId, sectionId, quiz(question("None right?", "Why", answer("Yes", false), answer("No", false))));
        block(lessonId, sectionId, quiz(question("Both right?", "Why", answer("Yes", true), answer("No", true))));
        block(lessonId, sectionId, quiz(question("No why?", null, answer("Yes", true), answer("No", false))));
        // The second question is the one missing something.
        block(lessonId, sectionId, quiz(
            question("Fine", "Why", answer("Yes", true), answer("No", false)),
            question("Later", "Why", answer("Yes", true))
        ));

        assertNotPublished(
            lessonId,
            "Fix 8 things before publishing: section 1 has a quiz with no questions; "
                + "section 1 has a quiz question with no text; "
                + "section 1 has a quiz question with fewer than 2 answers; "
                + "section 1 has a quiz answer with no text; "
                + "section 1 has a quiz question with no correct answer; "
                + "section 1 has a quiz question with more than one correct answer; "
                + "section 1 has a quiz question with no explanation; "
                + "section 1 has a quiz question with fewer than 2 answers."
        );
    }

    @Test
    void oneProblemIsOneThing() {
        UUID lessonId = readyLesson("publish-one-problem", List.of());
        section(lessonId, "Empty");

        assertNotPublished(lessonId, "Fix 1 thing before publishing: section 1 has no blocks.");
    }

    @Test
    void aLongListStopsAtTen() {
        UUID lessonId = readyLesson("publish-many-problems", List.of());
        for (int i = 0; i < 12; i++) {
            section(lessonId, "Empty " + i);
        }

        assertThatThrownBy(() -> publishService.publish(lessonId))
            .isInstanceOf(BadRequestException.class)
            .hasMessageStartingWith("Fix 12 things before publishing: section 1 has no blocks;")
            .hasMessageEndingWith("section 10 has no blocks; and 2 more.");
    }

    @Test
    void aRefusedPublishSavesNothing() {
        UUID lessonId = readyLesson("publish-refused", List.of());
        section(lessonId, "Empty");

        assertThatThrownBy(() -> publishService.publish(lessonId)).isInstanceOf(BadRequestException.class);
        flushAndClear();

        assertThat(copyOf(lessonId)).isEmpty();
        assertThat(lessonService.getLesson(lessonId).getStatus()).isEqualTo(LessonStatus.DRAFT);
    }

    @Test
    void anArchivedLessonMustBeRestoredFirst() {
        UUID lessonId = lessonWithContent("publish-archived");
        lessonService.changeStatus(lessonId, LessonStatus.ARCHIVED);

        assertNotPublished(lessonId, "Restore this lesson to a draft before publishing it.");
    }

    @Test
    void anUnknownLessonIsRefused() {
        assertNotPublished(UUID.randomUUID(), "Lesson not found.");
    }

    // ============================================
    // Unpublished Edits Stay Hidden
    // ============================================

    @Test
    void draftEditsStayOutOfTheCopyUntilPublished() {
        UUID lessonId = readyLesson("publish-hidden-edits", List.of("Java"));
        UUID sectionId = section(lessonId, "Original section");
        UUID blockId = block(lessonId, sectionId, heading("Original heading"));
        publishService.publish(lessonId);
        flushAndClear();
        String before = copyOf(lessonId).orElseThrow().getContent();

        // Edit every part readers see: details, a section, a block, and a new block.
        lessonService.updateLesson(lessonId, lessonRequest("publish-hidden-edits", "A new summary.", Area.BACK_END, List.of()));
        SectionRequest rename = new SectionRequest();
        rename.setTitle("Renamed section");
        sectionService.renameSection(lessonId, sectionId, rename);
        blockService.editBlock(lessonId, blockId, heading("Edited heading"));
        block(lessonId, sectionId, text("A new paragraph."));
        flushAndClear();

        PublishedContent unchanged = copyOf(lessonId).orElseThrow();
        assertThat(unchanged.getContent()).isEqualTo(before);
        assertThat(unchanged.getSummary()).isEqualTo("Store a hash, never the password.");
        assertThat(unchanged.getArea()).isEqualTo(Area.SECURITY);
        assertThat(unchanged.getTopics()).extracting(Topic::getName).containsExactly("Java");

        // "Publish changes" brings them all in.
        publishService.publish(lessonId);
        flushAndClear();

        PublishedContent updated = copyOf(lessonId).orElseThrow();
        assertThat(updated.getSummary()).isEqualTo("A new summary.");
        assertThat(updated.getArea()).isEqualTo(Area.BACK_END);
        assertThat(updated.getTopics()).isEmpty();
        PublishedDocument document = documentOf(updated);
        assertThat(document.sections().get(0).title()).isEqualTo("Renamed section");
        assertThat(document.sections().get(0).blocks()).hasSize(2);
        assertThat(document.sections().get(0).blocks().get(0))
            .isEqualTo(new PublishedBlock.Heading(blockId, "Edited heading"));
    }

    // ============================================
    // Taking A Lesson Off The Site
    // ============================================

    @Test
    void unpublishingDeletesTheCopy() {
        UUID lessonId = lessonWithContent("unpublish-copy");
        publishService.publish(lessonId);

        lessonService.changeStatus(lessonId, LessonStatus.DRAFT);
        flushAndClear();

        assertThat(copyOf(lessonId)).isEmpty();
    }

    @Test
    void archivingDeletesTheCopy() {
        UUID lessonId = lessonWithContent("archive-copy");
        publishService.publish(lessonId);

        lessonService.changeStatus(lessonId, LessonStatus.ARCHIVED);
        flushAndClear();

        assertThat(copyOf(lessonId)).isEmpty();
    }

    @Test
    void publishingAgainAfterUnpublishingBuildsAFreshCopy() {
        UUID lessonId = lessonWithContent("republish-copy");
        publishService.publish(lessonId);
        lessonService.changeStatus(lessonId, LessonStatus.DRAFT);

        publishService.publish(lessonId);
        flushAndClear();

        assertThat(copyOf(lessonId)).isPresent();
        assertThat(lessonService.getLesson(lessonId).getStatus()).isEqualTo(LessonStatus.PUBLISHED);
    }

    // ============================================
    // Helpers
    // ============================================

    private LessonRequest lessonRequest(String slug, String summary, Area area, List<String> topics) {
        LessonRequest request = new LessonRequest();
        request.setTitle("Hashing passwords");
        request.setSlug("publish-test-" + slug);
        request.setSummary(summary);
        request.setArea(area);
        request.setTopics(topics);
        return request;
    }

    // A draft with every detail publishing needs, but no content yet.
    private UUID readyLesson(String slug, List<String> topics) {
        return lessonService.createLesson(
            lessonRequest(slug, "Store a hash, never the password.", Area.SECURITY, topics)
        ).getId();
    }

    // A draft ready to publish: details, one section and one heading.
    private UUID lessonWithContent(String slug) {
        UUID lessonId = readyLesson(slug, List.of());
        block(lessonId, section(lessonId, "Section"), heading("Heading"));
        return lessonId;
    }

    private UUID section(UUID lessonId, String title) {
        SectionRequest request = new SectionRequest();
        request.setTitle(title);
        return sectionService.addSection(lessonId, request).getId();
    }

    private UUID block(UUID lessonId, UUID sectionId, BlockRequest request) {
        return blockService.addBlock(lessonId, sectionId, request).getId();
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

    private QuizQuestionRequest question(String question, String explanation, QuizAnswerRequest... answers) {
        QuizQuestionRequest request = new QuizQuestionRequest();
        request.setQuestion(question);
        request.setExplanation(explanation);
        request.setAnswers(List.of(answers));
        return request;
    }

    private QuizAnswerRequest answer(String answer, boolean correct) {
        QuizAnswerRequest request = new QuizAnswerRequest();
        request.setAnswer(answer);
        request.setCorrect(correct);
        return request;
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
        return imageRepository.save(new Image(
            documentIdOf(lessonId),
            "test/" + name + "-" + UUID.randomUUID(),
            "https://res.cloudinary.com/demo/image/upload/" + name + ".webp",
            1600,
            900,
            245_000,
            ImageFormat.WEBP
        ));
    }

    private UUID documentIdOf(UUID lessonId) {
        return lessonRepository.findById(lessonId).orElseThrow().getDocument().getId();
    }

    private Optional<PublishedContent> copyOf(UUID lessonId) {
        return publishedRepository.findById(documentIdOf(lessonId));
    }

    private PublishedDocument documentOf(PublishedContent copy) {
        return objectMapper.readValue(copy.getContent(), PublishedDocument.class);
    }

    private void assertNotPublished(UUID lessonId, String message) {
        assertThatThrownBy(() -> publishService.publish(lessonId))
            .isInstanceOf(BadRequestException.class)
            .hasMessage(message);
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
