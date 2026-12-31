package com.abodebase.api.content.controller;

import com.abodebase.api.auth.service.RegistrationRateLimitService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks the block endpoints over HTTP: who may use them, the JSON shape with
 * its "type" field (ADR-0017), and what they send back. The rules themselves
 * are in BlockServiceTest. Each test is rolled back afterwards.
 *
 * Tests Include:
 * Who Can Use It
 * Missing CSRF
 * Add
 * Invalid Input
 * Edit
 * Delete
 * Reorder
 * Load The Editor
 * Unknown ID
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminBlockControllerTest {

    private static final String LESSONS = "/api/admin/lessons";

    private static final String HEADING = "{\"type\": \"HEADING\", \"text\": \"Why hash\"}";
    private static final String CODE =
        "{\"type\": \"CODE\", \"language\": \"JAVA\", \"code\": \"encoder.encode(password);\"}";
    private static final String KEY_WORD =
        "{\"type\": \"KEY_WORD\", \"term\": \"Salt\", \"definition\": \"Random data added before hashing.\"}";
    private static final String QUIZ = """
        {"type": "QUIZ", "questions": [{
            "question": "What should the database store?",
            "explanation": "A stolen hash doesn't reveal the password.",
            "answers": [
                {"answer": "The password", "correct": false},
                {"answer": "A hash of the password", "correct": true}
            ]
        }]}
        """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RegistrationRateLimitService registrationRateLimitService;

    @BeforeEach
    void resetRegistrationRateLimiter() {
        registrationRateLimitService.resetAllAttempts();
    }

    // ============================================
    // Who Can Use It
    // ============================================

    @Test
    void aSignedOutVisitorCannotLoadTheContent() throws Exception {
        mockMvc.perform(get(LESSONS + "/" + UUID.randomUUID() + "/content"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void aRegularUserCannotLoadTheContent() throws Exception {
        String lessonId = createLesson(loginAsAdmin(), "user-cannot-load");

        mockMvc.perform(get(LESSONS + "/" + lessonId + "/content").session(loginAsNewUser()))
            .andExpect(status().isForbidden());
    }

    @Test
    void aRegularUserCannotAddABlock() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "user-cannot-add-block");
        String sectionId = addSection(admin, lessonId);

        mockMvc.perform(
            post(blocksIn(lessonId, sectionId))
                .with(csrf())
                .session(loginAsNewUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(HEADING)
        )
        .andExpect(status().isForbidden());
    }

    // ============================================
    // Missing CSRF
    // ============================================

    @Test
    void addingWithoutACsrfTokenIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "add-block-no-token");
        String sectionId = addSection(admin, lessonId);

        mockMvc.perform(
            post(blocksIn(lessonId, sectionId))
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(HEADING)
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void editingWithoutACsrfTokenIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "edit-block-no-token");
        String blockId = addBlock(admin, lessonId, addSection(admin, lessonId), HEADING);

        mockMvc.perform(
            put(block(lessonId, blockId))
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(HEADING)
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deletingWithoutACsrfTokenIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "delete-block-no-token");
        String blockId = addBlock(admin, lessonId, addSection(admin, lessonId), HEADING);

        mockMvc.perform(delete(block(lessonId, blockId)).session(admin))
            .andExpect(status().isForbidden());
    }

    // ============================================
    // Add
    // ============================================

    @Test
    void theAdminCanAddAHeading() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-adds-heading");
        String sectionId = addSection(admin, lessonId);

        mockMvc.perform(
            post(blocksIn(lessonId, sectionId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(HEADING)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").isNotEmpty())
        .andExpect(jsonPath("$.type").value("HEADING"))
        .andExpect(jsonPath("$.text").value("Why hash"))
        .andExpect(jsonPath("$.displayOrder").value(0));
    }

    @Test
    void theAdminCanAddCode() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-adds-code");
        String sectionId = addSection(admin, lessonId);

        mockMvc.perform(
            post(blocksIn(lessonId, sectionId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(CODE)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.type").value("CODE"))
        .andExpect(jsonPath("$.language").value("JAVA"))
        .andExpect(jsonPath("$.code").value("encoder.encode(password);"));
    }

    @Test
    void theAdminCanAddAKeyWord() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-adds-key-word");
        String sectionId = addSection(admin, lessonId);

        mockMvc.perform(
            post(blocksIn(lessonId, sectionId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(KEY_WORD)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.type").value("KEY_WORD"))
        .andExpect(jsonPath("$.term").value("Salt"))
        .andExpect(jsonPath("$.definition").value("Random data added before hashing."));
    }

    @Test
    void theAdminCanAddAQuiz() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-adds-quiz");
        String sectionId = addSection(admin, lessonId);

        mockMvc.perform(
            post(blocksIn(lessonId, sectionId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(QUIZ)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.type").value("QUIZ"))
        .andExpect(jsonPath("$.questions[0].id").isNotEmpty())
        .andExpect(jsonPath("$.questions[0].question").value("What should the database store?"))
        .andExpect(jsonPath("$.questions[0].explanation").value("A stolen hash doesn't reveal the password."))
        .andExpect(jsonPath("$.questions[0].answers[1].id").isNotEmpty())
        .andExpect(jsonPath("$.questions[0].answers[1].answer").value("A hash of the password"))
        .andExpect(jsonPath("$.questions[0].answers[1].correct").value(true));
    }

    // An ID the quiz doesn't have means the editor's copy is out of date.
    @Test
    void aQuizEditNamingAnotherQuestionIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-quiz-stale");
        String blockId = addBlock(admin, lessonId, addSection(admin, lessonId), QUIZ);

        mockMvc.perform(
            put(block(lessonId, blockId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\": \"QUIZ\", \"questions\": [{\"id\": \"" + UUID.randomUUID() + "\"}]}")
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail")
            .value("The quiz has changed since this page loaded. Reload it and try again."));
    }

    // The upload comes with its own endpoint; until a file is chosen the block
    // is empty, and every field comes back as null.
    @Test
    void theAdminCanAddAnEmptyImageBlock() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-adds-image");
        String sectionId = addSection(admin, lessonId);

        mockMvc.perform(
            post(blocksIn(lessonId, sectionId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\": \"IMAGE\", \"description\": \"A salted hash.\"}")
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.type").value("IMAGE"))
        .andExpect(jsonPath("$.image").value(nullValue()))
        .andExpect(jsonPath("$.description").value("A salted hash."))
        .andExpect(jsonPath("$.caption").value(nullValue()));
    }

    // ============================================
    // Invalid Input
    // ============================================

    @Test
    void anImageDescriptionLongerThan250CharactersIsRefused() throws Exception {
        assertAddRefused(
            "image-description-too-long",
            "{\"type\": \"IMAGE\", \"description\": \"" + "a".repeat(251) + "\"}",
            "$.errors.description[0]",
            "Description must be at most 250 characters"
        );
    }

    @Test
    void anImageCaptionLongerThan200CharactersIsRefused() throws Exception {
        assertAddRefused(
            "image-caption-too-long",
            "{\"type\": \"IMAGE\", \"caption\": \"" + "a".repeat(201) + "\"}",
            "$.errors.caption[0]",
            "Caption must be at most 200 characters"
        );
    }

    @Test
    void anUnknownImageIsNotFound() throws Exception {
        assertAddRefused(
            "image-unknown",
            "{\"type\": \"IMAGE\", \"imageId\": \"" + UUID.randomUUID() + "\"}",
            "$.detail",
            "Image not found."
        );
    }

    @Test
    void anImageIdThatIsNotAUuidIsRefused() throws Exception {
        assertUnreadable("image-id-not-uuid", "{\"type\": \"IMAGE\", \"imageId\": \"salt.png\"}");
    }

    @Test
    void codeWithoutALanguageIsRefused() throws Exception {
        assertAddRefused(
            "code-no-language",
            "{\"type\": \"CODE\", \"code\": \"x\"}",
            "$.errors.language[0]",
            "Choose a language"
        );
    }

    @Test
    void aHeadingLongerThan120CharactersIsRefused() throws Exception {
        assertAddRefused(
            "heading-too-long",
            "{\"type\": \"HEADING\", \"text\": \"" + "a".repeat(121) + "\"}",
            "$.errors.text[0]",
            "Heading must be at most 120 characters"
        );
    }

    @Test
    void textLongerThan10000CharactersIsRefused() throws Exception {
        assertAddRefused(
            "text-too-long",
            "{\"type\": \"TEXT\", \"markdown\": \"" + "a".repeat(10001) + "\"}",
            "$.errors.markdown[0]",
            "Text must be at most 10,000 characters"
        );
    }

    @Test
    void aTermLongerThan80CharactersIsRefused() throws Exception {
        assertAddRefused(
            "term-too-long",
            "{\"type\": \"KEY_WORD\", \"term\": \"" + "a".repeat(81) + "\"}",
            "$.errors.term[0]",
            "Term must be at most 80 characters"
        );
    }

    @Test
    void aDefinitionLongerThan500CharactersIsRefused() throws Exception {
        assertAddRefused(
            "definition-too-long",
            "{\"type\": \"KEY_WORD\", \"definition\": \"" + "a".repeat(501) + "\"}",
            "$.errors.definition[0]",
            "Definition must be at most 500 characters"
        );
    }

    @Test
    void aQuizWithMoreThan5QuestionsIsRefused() throws Exception {
        assertAddRefused(
            "quiz-too-many-questions",
            "{\"type\": \"QUIZ\", \"questions\": [{}, {}, {}, {}, {}, {}]}",
            "$.errors.questions[0]",
            "A quiz can have at most 5 questions"
        );
    }

    @Test
    void aQuestionWithMoreThan4AnswersIsRefused() throws Exception {
        assertAddRefused(
            "quiz-too-many-answers",
            "{\"type\": \"QUIZ\", \"questions\": [{\"answers\": [{}, {}, {}, {}, {}]}]}",
            "$.errors['questions[0].answers'][0]",
            "A question can have at most 4 answers"
        );
    }

    @Test
    void quizTextOverItsLimitsIsRefused() throws Exception {
        assertAddRefused(
            "quiz-question-too-long",
            "{\"type\": \"QUIZ\", \"questions\": [{\"question\": \"" + "a".repeat(251) + "\"}]}",
            "$.errors['questions[0].question'][0]",
            "Question must be at most 250 characters"
        );
        assertAddRefused(
            "quiz-explanation-too-long",
            "{\"type\": \"QUIZ\", \"questions\": [{\"explanation\": \"" + "a".repeat(501) + "\"}]}",
            "$.errors['questions[0].explanation'][0]",
            "Explanation must be at most 500 characters"
        );
        assertAddRefused(
            "quiz-answer-too-long",
            "{\"type\": \"QUIZ\", \"questions\": [{\"answers\": [{\"answer\": \"" + "a".repeat(201) + "\"}]}]}",
            "$.errors['questions[0].answers[0].answer'][0]",
            "Answer must be at most 200 characters"
        );
    }

    @Test
    void aMissingQuestionIsRefused() throws Exception {
        assertAddRefused(
            "quiz-null-question",
            "{\"type\": \"QUIZ\", \"questions\": [null]}",
            "$.errors['questions[0]'][0]",
            "Question can't be empty"
        );
    }

    // An unknown or missing type is refused while the JSON is read, before
    // validation. It must be a 400, and must not name any Java class.
    @Test
    void anUnknownTypeIsRefused() throws Exception {
        assertUnreadable("unknown-type", "{\"type\": \"NOT_A_TYPE\", \"text\": \"x\"}");
    }

    @Test
    void aMissingTypeIsRefused() throws Exception {
        assertUnreadable("missing-type", "{\"text\": \"x\"}");
    }

    // ============================================
    // Edit
    // ============================================

    @Test
    void theAdminCanEditABlock() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-edits-block");
        String blockId = addBlock(admin, lessonId, addSection(admin, lessonId), CODE);

        mockMvc.perform(
            put(block(lessonId, blockId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\": \"CODE\", \"language\": \"SQL\", \"code\": \"SELECT 1;\"}")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(blockId))
        .andExpect(jsonPath("$.language").value("SQL"))
        .andExpect(jsonPath("$.code").value("SELECT 1;"));
    }

    @Test
    void changingABlocksTypeIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "edit-changes-type");
        String blockId = addBlock(admin, lessonId, addSection(admin, lessonId), HEADING);

        mockMvc.perform(
            put(block(lessonId, blockId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(CODE)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail")
            .value("A block's type can't be changed. Delete it and add a new one."));
    }

    // ============================================
    // Delete
    // ============================================

    @Test
    void theAdminCanDeleteABlock() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-deletes-block");
        String blockId = addBlock(admin, lessonId, addSection(admin, lessonId), HEADING);

        mockMvc.perform(delete(block(lessonId, blockId)).with(csrf()).session(admin))
            .andExpect(status().isNoContent());

        // Deleting it again finds nothing.
        mockMvc.perform(delete(block(lessonId, blockId)).with(csrf()).session(admin))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("Block not found."));
    }

    // ============================================
    // Reorder
    // ============================================

    @Test
    void theAdminCanMoveABlockToAnotherSection() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-moves-block");
        String from = addSection(admin, lessonId);
        String to = addSection(admin, lessonId);
        String heading = addBlock(admin, lessonId, from, HEADING);
        String code = addBlock(admin, lessonId, from, CODE);

        mockMvc.perform(
            put(LESSONS + "/" + lessonId + "/blocks/order")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(layoutJson(from, List.of(code), to, List.of(heading)))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.sections[0].blocks[0].id").value(code))
        .andExpect(jsonPath("$.sections[0].blocks[0].displayOrder").value(0))
        .andExpect(jsonPath("$.sections[1].blocks[0].id").value(heading))
        .andExpect(jsonPath("$.sections[1].blocks[0].type").value("HEADING"));
    }

    @Test
    void aLayoutThatDoesNotMatchTheLessonIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "layout-mismatch");
        String sectionId = addSection(admin, lessonId);
        addBlock(admin, lessonId, sectionId, HEADING);

        mockMvc.perform(
            put(LESSONS + "/" + lessonId + "/blocks/order")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(layoutJson(sectionId, List.of()))
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail")
            .value("The lesson has changed since this page loaded. Reload it and try again."));
    }

    @Test
    void aMissingLayoutIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "layout-missing");

        mockMvc.perform(
            put(LESSONS + "/" + lessonId + "/blocks/order")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.sections[0]").value("The layout is required"));
    }

    @Test
    void aSectionWithoutItsBlockListIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "layout-no-block-list");
        String sectionId = addSection(admin, lessonId);

        mockMvc.perform(
            put(LESSONS + "/" + lessonId + "/blocks/order")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"sections\": [{\"sectionId\": \"" + sectionId + "\"}]}")
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void reorderingWithoutACsrfTokenIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "layout-no-token");
        String sectionId = addSection(admin, lessonId);

        mockMvc.perform(
            put(LESSONS + "/" + lessonId + "/blocks/order")
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(layoutJson(sectionId, List.of()))
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void aRegularUserCannotReorderBlocks() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "layout-user");
        String sectionId = addSection(admin, lessonId);

        mockMvc.perform(
            put(LESSONS + "/" + lessonId + "/blocks/order")
                .with(csrf())
                .session(loginAsNewUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(layoutJson(sectionId, List.of()))
        )
        .andExpect(status().isForbidden());
    }

    // ============================================
    // Load The Editor
    // ============================================

    @Test
    void theAdminCanLoadTheContent() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-loads-content");
        String sectionId = addSection(admin, lessonId);
        addBlock(admin, lessonId, sectionId, HEADING);
        addBlock(admin, lessonId, sectionId, CODE);
        addSection(admin, lessonId);

        mockMvc.perform(get(LESSONS + "/" + lessonId + "/content").session(admin))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sections.length()").value(2))
            .andExpect(jsonPath("$.sections[0].id").value(sectionId))
            .andExpect(jsonPath("$.sections[0].blocks[0].type").value("HEADING"))
            .andExpect(jsonPath("$.sections[0].blocks[1].type").value("CODE"))
            .andExpect(jsonPath("$.sections[0].blocks[1].language").value("JAVA"))
            .andExpect(jsonPath("$.sections[1].blocks.length()").value(0));
    }

    // ============================================
    // Unknown ID
    // ============================================

    @Test
    void anUnknownLessonIsRefused() throws Exception {
        mockMvc.perform(get(LESSONS + "/" + UUID.randomUUID() + "/content").session(loginAsAdmin()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("Lesson not found."));
    }

    @Test
    void aBlockFromAnotherLessonIsNotFound() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "block-mine");
        String otherLessonId = createLesson(admin, "block-theirs");
        String theirs = addBlock(admin, otherLessonId, addSection(admin, otherLessonId), HEADING);

        mockMvc.perform(
            put(block(lessonId, theirs))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(HEADING)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("Block not found."));
    }

    @Test
    void aBlockIdThatIsNotAUuidIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "block-bad-id");

        mockMvc.perform(delete(block(lessonId, "not-an-id")).with(csrf()).session(admin))
            .andExpect(status().isBadRequest());
    }

    // ============================================
    // Helpers
    // ============================================

    private String blocksIn(String lessonId, String sectionId) {
        return LESSONS + "/" + lessonId + "/sections/" + sectionId + "/blocks";
    }

    private String block(String lessonId, String blockId) {
        return LESSONS + "/" + lessonId + "/blocks/" + blockId;
    }

    // Pairs of arguments: a section ID, then the list of its block IDs.
    private String layoutJson(Object... sectionsAndBlocks) {
        var node = objectMapper.createObjectNode();
        var sections = node.putArray("sections");
        for (int i = 0; i < sectionsAndBlocks.length; i += 2) {
            var section = sections.addObject();
            section.put("sectionId", (String) sectionsAndBlocks[i]);
            var blockIds = section.putArray("blockIds");
            for (Object id : (List<?>) sectionsAndBlocks[i + 1]) {
                blockIds.add((String) id);
            }
        }
        return node.toString();
    }

    private void assertAddRefused(String slug, String body, String field, String message) throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, slug);
        String sectionId = addSection(admin, lessonId);

        mockMvc.perform(
            post(blocksIn(lessonId, sectionId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath(field).value(message));
    }

    private void assertUnreadable(String slug, String body) throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, slug);
        String sectionId = addSection(admin, lessonId);

        mockMvc.perform(
            post(blocksIn(lessonId, sectionId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
        )
        .andExpect(status().isBadRequest())
        .andExpect(content().string(not(containsString("com.abodebase"))));
    }

    private String createLesson(MockHttpSession admin, String slug) throws Exception {
        String response = mockMvc.perform(
            post(LESSONS)
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "Blocks test",
                        "slug": "block-api-%s"
                    }
                    """.formatted(slug))
        )
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString();

        return idOf(response);
    }

    private String addSection(MockHttpSession admin, String lessonId) throws Exception {
        String response = mockMvc.perform(
            post(LESSONS + "/" + lessonId + "/sections")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        )
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString();

        return idOf(response);
    }

    private String addBlock(MockHttpSession admin, String lessonId, String sectionId, String body) throws Exception {
        String response = mockMvc.perform(
            post(blocksIn(lessonId, sectionId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
        )
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString();

        return idOf(response);
    }

    private String idOf(String json) {
        JsonNode node = objectMapper.readTree(json);
        return node.get("id").asString();
    }

    // The admin's details come from the environment, never from this file.
    private MockHttpSession loginAsAdmin() throws Exception {
        return login(
            System.getenv("ABODEBASE_ADMIN_EMAIL"),
            System.getenv("ABODEBASE_ADMIN_PASSWORD")
        );
    }

    // Registers a fresh USER with a unique name, then signs in.
    private MockHttpSession loginAsNewUser() throws Exception {
        String unique = String.valueOf(System.nanoTime());
        String username = "blockuser" + unique;
        String email = username + "@example.com";
        String password = "Password123!";

        mockMvc.perform(
            post("/api/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "username": "%s",
                        "email": "%s",
                        "password": "%s"
                    }
                    """.formatted(username, email, password))
        )
        .andExpect(status().isCreated());

        return login(email, password);
    }

    private MockHttpSession login(String identifier, String password) throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(
            post("/api/auth/login")
                .with(csrf())
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "identifier": "%s",
                        "password": "%s"
                    }
                    """.formatted(identifier, password))
        )
        .andExpect(status().isOk());

        return session;
    }
}
