package com.abodebase.api.content.controller;

import com.abodebase.api.content.dto.LessonRequest;
import com.abodebase.api.content.dto.Area;
import com.abodebase.api.content.dto.LessonStatus;
import com.abodebase.api.content.dto.AdminLessonResponse;
import com.abodebase.api.content.dto.HeadingBlockRequest;
import com.abodebase.api.content.dto.KeyWordBlockRequest;
import com.abodebase.api.content.dto.QuizAnswerRequest;
import com.abodebase.api.content.dto.QuizBlockRequest;
import com.abodebase.api.content.dto.QuizQuestionRequest;
import com.abodebase.api.content.dto.SectionRequest;
import com.abodebase.api.content.service.BlockService;
import com.abodebase.api.content.service.LessonService;
import com.abodebase.api.content.service.PublishService;
import com.abodebase.api.content.service.SectionService;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks what visitors can read, signed out: published lessons only, filtered
 * and sorted, and one lesson by its web address (ADR-0015). Every test is
 * rolled back afterwards.
 *
 * Tests Include:
 * Only Published Lessons
 * Only What Was Published
 * Filters
 * Sorting
 * One Lesson
 * Filter Choices
 * Invalid Input
 * Only Reading Is Public
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LessonControllerTest {

    private static final String LESSONS = "/api/lessons";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SectionService sectionService;

    @Autowired
    private BlockService blockService;

    @Autowired
    private PublishService publishService;

    // ============================================
    // Only Published Lessons
    // ============================================

    @Test
    void aSignedOutVisitorSeesOnlyPublishedLessons() throws Exception {
        published("visible-lesson", "Visible lesson", Area.BACK_END, List.of());
        draft("hidden-draft");
        archived("hidden-archived");

        mockMvc.perform(get(LESSONS).param("size", "50"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[*].slug").value(hasItem("visible-lesson")))
            .andExpect(jsonPath("$.items[*].slug").value(not(hasItem("hidden-draft"))))
            .andExpect(jsonPath("$.items[*].slug").value(not(hasItem("hidden-archived"))));
    }

    @Test
    void aPublishedLessonShowsWhatTheCardNeeds() throws Exception {
        published("card-lesson", "Card lesson", Area.SECURITY, List.of("HTTP"));

        mockMvc.perform(get(LESSONS).param("topic", "http"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].slug").value("card-lesson"))
            .andExpect(jsonPath("$.items[0].title").value("Card lesson"))
            .andExpect(jsonPath("$.items[0].summary").value("Ready to read."))
            .andExpect(jsonPath("$.items[0].area").value("SECURITY"))
            .andExpect(jsonPath("$.items[0].topics[0].name").value("HTTP"))
            .andExpect(jsonPath("$.items[0].topics[0].slug").value("http"))
            .andExpect(jsonPath("$.items[0].publishedAt").isNotEmpty())
            .andExpect(jsonPath("$.items[0].sectionCount").value(1))
            .andExpect(jsonPath("$.items[0].keyWordCount").value(0))
            .andExpect(jsonPath("$.items[0].quizCount").value(0))
            .andExpect(jsonPath("$.items[0].id").doesNotExist())
            .andExpect(jsonPath("$.items[0].status").doesNotExist());
    }

    // What a lesson holds, for the home page's cards: counted on the list and
    // the lesson page alike.
    @Test
    void theCountsSayWhatALessonHolds() throws Exception {
        UUID id = lessonService.createLesson(request("counted-lesson", "Counted", Area.SECURITY)).getId();
        UUID words = section(id, "Words");
        blockService.addBlock(id, words, heading("Salt and pepper"));
        blockService.addBlock(id, words, keyWord("Salt"));
        blockService.addBlock(id, words, keyWord("Pepper"));
        blockService.addBlock(id, section(id, "Check"), quiz());
        publishService.publish(id);

        mockMvc.perform(get(LESSONS).param("size", "50"))
            .andExpect(jsonPath("$.items[?(@.slug == 'counted-lesson')].sectionCount").value(hasItem(2)))
            .andExpect(jsonPath("$.items[?(@.slug == 'counted-lesson')].keyWordCount").value(hasItem(2)))
            .andExpect(jsonPath("$.items[?(@.slug == 'counted-lesson')].quizCount").value(hasItem(1)));
        mockMvc.perform(get(LESSONS + "/counted-lesson"))
            .andExpect(jsonPath("$.sectionCount").value(2))
            .andExpect(jsonPath("$.keyWordCount").value(2))
            .andExpect(jsonPath("$.quizCount").value(1));
    }

    // The counts come from the published copy, so a draft block changes them
    // only at "Publish changes".
    @Test
    void theCountsChangeOnlyWhenPublished() throws Exception {
        UUID id = published("counts-hidden", "Counts hidden", Area.BACK_END, List.of());
        UUID sectionId = blockService.getContent(id).getSections().get(0).getId();
        blockService.addBlock(id, sectionId, keyWord("Draft word"));
        entityManager.flush();

        mockMvc.perform(get(LESSONS + "/counts-hidden"))
            .andExpect(jsonPath("$.keyWordCount").value(0));

        publishService.publish(id);
        entityManager.flush();

        mockMvc.perform(get(LESSONS + "/counts-hidden"))
            .andExpect(jsonPath("$.keyWordCount").value(1));
    }

    // ============================================
    // Only What Was Published (ADR-0006)
    // ============================================

    @Test
    void theLessonPageCarriesTheBody() throws Exception {
        published("body-lesson", "Body lesson", Area.BACK_END, List.of());

        mockMvc.perform(get(LESSONS + "/body-lesson"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.sections[0].title").value("Section"))
            .andExpect(jsonPath("$.content.sections[0].id").isNotEmpty())
            .andExpect(jsonPath("$.content.sections[0].blocks[0].type").value("HEADING"))
            .andExpect(jsonPath("$.content.sections[0].blocks[0].text").value("Heading"))
            .andExpect(jsonPath("$.content.sections[0].blocks[0].id").isNotEmpty());
    }

    @Test
    void theListLeavesTheBodyOut() throws Exception {
        published("list-no-body", "List no body", Area.BACK_END, List.of("Kotlin"));

        mockMvc.perform(get(LESSONS).param("topic", "kotlin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].slug").value("list-no-body"))
            .andExpect(jsonPath("$.items[0].content").doesNotExist());
    }

    @Test
    void draftEditsStayHiddenUntilPublished() throws Exception {
        UUID id = published("hidden-edits", "Published title", Area.BACK_END, List.of("Go"));
        String updatedBefore = updatedAtOf("hidden-edits");

        editDraft(id, "hidden-edits", "Draft title", Area.SECURITY, List.of("Rust"));
        entityManager.flush();

        // The page, the list and the filters all still show what was published.
        mockMvc.perform(get(LESSONS + "/hidden-edits"))
            .andExpect(jsonPath("$.title").value("Published title"))
            .andExpect(jsonPath("$.summary").value("Ready to read."))
            .andExpect(jsonPath("$.area").value("BACK_END"))
            .andExpect(jsonPath("$.topics[*].name").value(hasItem("Go")))
            .andExpect(jsonPath("$.updatedAt").value(updatedBefore));
        mockMvc.perform(get(LESSONS).param("topic", "go"))
            .andExpect(jsonPath("$.items[0].title").value("Published title"));
        mockMvc.perform(get(LESSONS).param("topic", "rust").param("size", "50"))
            .andExpect(jsonPath("$.items[*].slug").value(not(hasItem("hidden-edits"))));
        mockMvc.perform(get(LESSONS).param("area", "SECURITY").param("size", "50"))
            .andExpect(jsonPath("$.items[*].slug").value(not(hasItem("hidden-edits"))));

        // "Publish changes" brings them in.
        publishService.publish(id);
        entityManager.flush();

        mockMvc.perform(get(LESSONS + "/hidden-edits"))
            .andExpect(jsonPath("$.title").value("Draft title"))
            .andExpect(jsonPath("$.summary").value("An unpublished summary."))
            .andExpect(jsonPath("$.area").value("SECURITY"))
            .andExpect(jsonPath("$.topics[*].name").value(hasItem("Rust")))
            .andExpect(jsonPath("$.topics[*].name").value(not(hasItem("Go"))));
    }

    @Test
    void anUnpublishedLessonLeavesTheSite() throws Exception {
        UUID id = published("unpublished-lesson", "Unpublished lesson", Area.BACK_END, List.of());

        lessonService.changeStatus(id, LessonStatus.DRAFT);
        entityManager.flush();

        mockMvc.perform(get(LESSONS + "/unpublished-lesson"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("Lesson not found."));
    }

    // ============================================
    // Filters
    // ============================================

    @Test
    void lessonsCanBeFilteredByArea() throws Exception {
        published("front-lesson", "Front lesson", Area.FRONT_END, List.of());
        published("back-lesson", "Back lesson", Area.BACK_END, List.of());

        mockMvc.perform(get(LESSONS).param("area", "FRONT_END").param("size", "50"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[*].slug").value(hasItem("front-lesson")))
            .andExpect(jsonPath("$.items[*].slug").value(not(hasItem("back-lesson"))))
            .andExpect(jsonPath("$.items[*].area").value(not(hasItem("BACK_END"))));
    }

    @Test
    void lessonsCanBeFilteredByTopic() throws Exception {
        published("java-lesson", "Java lesson", Area.BACK_END, List.of("Java", "Spring Boot"));
        published("sql-lesson", "SQL lesson", Area.DATABASES, List.of("SQL"));

        mockMvc.perform(get(LESSONS).param("topic", "spring-boot").param("size", "50"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[*].slug").value(hasItem("java-lesson")))
            .andExpect(jsonPath("$.items[*].slug").value(not(hasItem("sql-lesson"))));
    }

    @Test
    void areaAndTopicCanBeCombined() throws Exception {
        published("both-match", "Both match", Area.BACK_END, List.of("MySQL"));
        published("wrong-area", "Wrong area", Area.DATABASES, List.of("MySQL"));

        mockMvc.perform(
            get(LESSONS).param("area", "BACK_END").param("topic", "mysql").param("size", "50")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items[*].slug").value(hasItem("both-match")))
        .andExpect(jsonPath("$.items[*].slug").value(not(hasItem("wrong-area"))));
    }

    // ============================================
    // Sorting
    // ============================================

    @Test
    void lessonsCanBeSortedAToZ() throws Exception {
        published("zebra-lesson", "Zebra crossing", Area.FRONT_END, List.of("Sorting Test"));
        published("apple-lesson", "Apple pie", Area.FRONT_END, List.of("Sorting Test"));

        mockMvc.perform(get(LESSONS).param("topic", "sorting-test").param("sort", "TITLE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].slug").value("apple-lesson"))
            .andExpect(jsonPath("$.items[1].slug").value("zebra-lesson"));
    }

    // ============================================
    // One Lesson
    // ============================================

    @Test
    void aPublishedLessonCanBeReadByItsWebAddress() throws Exception {
        published("read-on-its-own", "Read on its own", Area.BACK_END, List.of());

        mockMvc.perform(get(LESSONS + "/read-on-its-own"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Read on its own"))
            .andExpect(jsonPath("$.area").value("BACK_END"));
    }

    @Test
    void aDraftCannotBeReadByItsWebAddress() throws Exception {
        draft("secret-draft");

        mockMvc.perform(get(LESSONS + "/secret-draft"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("Lesson not found."));
    }

    @Test
    void anUnknownWebAddressIsRefused() throws Exception {
        mockMvc.perform(get(LESSONS + "/no-such-lesson"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("Lesson not found."));
    }

    // ============================================
    // Filter Choices
    // ============================================

    @Test
    void filterChoicesCoverOnlyPublishedLessons() throws Exception {
        published("filters-published", "Filters published", Area.MOBILE, List.of("Published Topic"));

        LessonRequest hidden = request("filters-draft", "Filters draft", Area.DEVOPS_TOOLS);
        hidden.setTopics(List.of("Draft Only Topic"));
        lessonService.createLesson(hidden);

        mockMvc.perform(get(LESSONS + "/filters"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.areas").value(hasItem("MOBILE")))
            .andExpect(jsonPath("$.areas").value(not(hasItem("DEVOPS_TOOLS"))))
            .andExpect(jsonPath("$.topics[*].slug").value(hasItems("published-topic")))
            .andExpect(jsonPath("$.topics[*].slug").value(not(hasItem("draft-only-topic"))));
    }

    // ============================================
    // Invalid Input
    // ============================================

    @Test
    void anUnknownAreaIsRefused() throws Exception {
        mockMvc.perform(get(LESSONS).param("area", "COOKING"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void anUnknownSortIsRefused() throws Exception {
        mockMvc.perform(get(LESSONS).param("sort", "RANDOM"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void aBadlyFormedTopicIsRefused() throws Exception {
        mockMvc.perform(get(LESSONS).param("topic", "<script>"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void aPageLargerThanFiftyIsRefused() throws Exception {
        mockMvc.perform(get(LESSONS).param("size", "51"))
            .andExpect(status().isBadRequest());
    }

    // ============================================
    // Only Reading Is Public
    // ============================================

    @Test
    void writingToThePublicPathNeedsASession() throws Exception {
        mockMvc.perform(
            post(LESSONS)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        )
        .andExpect(status().isUnauthorized());
    }

    // ============================================
    // Helpers
    // ============================================

    private LessonRequest request(String slug, String title, Area area) {
        LessonRequest request = new LessonRequest();
        request.setTitle(title);
        request.setSlug(slug);
        request.setSummary("Ready to read.");
        request.setArea(area);
        return request;
    }

    private UUID published(String slug, String title, Area area, List<String> topics) {
        LessonRequest request = request(slug, title, area);
        request.setTopics(topics);
        UUID id = lessonService.createLesson(request).getId();
        publish(id);
        return id;
    }

    // A draft edit of a published lesson: new details, saved but not published.
    private void editDraft(UUID id, String slug, String title, Area area, List<String> topics) {
        LessonRequest request = request(slug, title, area);
        request.setSummary("An unpublished summary.");
        request.setTopics(topics);
        lessonService.updateLesson(id, request);
    }

    // Gives the lesson the content publishing needs, then publishes it.
    private AdminLessonResponse publish(UUID lessonId) {
        SectionRequest section = new SectionRequest();
        section.setTitle("Section");
        UUID sectionId = sectionService.addSection(lessonId, section).getId();
        HeadingBlockRequest heading = new HeadingBlockRequest();
        heading.setText("Heading");
        blockService.addBlock(lessonId, sectionId, heading);
        return publishService.publish(lessonId);
    }

    private UUID section(UUID lessonId, String title) {
        SectionRequest section = new SectionRequest();
        section.setTitle(title);
        return sectionService.addSection(lessonId, section).getId();
    }

    private HeadingBlockRequest heading(String text) {
        HeadingBlockRequest heading = new HeadingBlockRequest();
        heading.setText(text);
        return heading;
    }

    private KeyWordBlockRequest keyWord(String term) {
        KeyWordBlockRequest keyWord = new KeyWordBlockRequest();
        keyWord.setTerm(term);
        keyWord.setDefinition("A seasoning.");
        return keyWord;
    }

    // A quiz ready to publish: one question, two answers, the second correct.
    private QuizBlockRequest quiz() {
        QuizAnswerRequest wrong = new QuizAnswerRequest();
        wrong.setAnswer("Pepper");
        QuizAnswerRequest right = new QuizAnswerRequest();
        right.setAnswer("Salt");
        right.setCorrect(true);
        QuizQuestionRequest question = new QuizQuestionRequest();
        question.setQuestion("Which is added before hashing?");
        question.setExplanation("Salt is random data added to a password.");
        question.setAnswers(List.of(wrong, right));
        QuizBlockRequest quiz = new QuizBlockRequest();
        quiz.setQuestions(List.of(question));
        return quiz;
    }

    private String updatedAtOf(String slug) throws Exception {
        String json = mockMvc.perform(get(LESSONS + "/" + slug))
            .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(json).get("updatedAt").asString();
    }

    private void draft(String slug) {
        lessonService.createLesson(request(slug, "Draft", Area.BACK_END));
    }

    private void archived(String slug) {
        UUID id = lessonService.createLesson(request(slug, "Archived", Area.BACK_END)).getId();
        lessonService.changeStatus(id, LessonStatus.ARCHIVED);
    }
}
