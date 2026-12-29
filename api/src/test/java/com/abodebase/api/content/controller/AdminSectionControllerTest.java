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

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks the section endpoints over HTTP: who may use them, what they accept
 * and what they send back. The rules themselves are in SectionServiceTest.
 * Each test is rolled back afterwards.
 *
 * Tests Include:
 * Who Can Use It
 * Missing CSRF
 * Add
 * Rename
 * Reorder
 * Delete
 * Unknown ID
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminSectionControllerTest {

    private static final String LESSONS = "/api/admin/lessons";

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
    void aSignedOutVisitorCannotAddASection() throws Exception {
        mockMvc.perform(
            post(sections(UUID.randomUUID().toString()))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(titleJson("Sneaky"))
        )
        .andExpect(status().isUnauthorized());
    }

    @Test
    void aRegularUserCannotAddASection() throws Exception {
        String lessonId = createLesson(loginAsAdmin(), "user-cannot-add");

        mockMvc.perform(
            post(sections(lessonId))
                .with(csrf())
                .session(loginAsNewUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(titleJson("Sneaky"))
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void aRegularUserCannotDeleteASection() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "user-cannot-delete");
        String sectionId = addSection(admin, lessonId, "Keep me");

        mockMvc.perform(
            delete(sections(lessonId) + "/" + sectionId)
                .with(csrf())
                .session(loginAsNewUser())
        )
        .andExpect(status().isForbidden());
    }

    // ============================================
    // Missing CSRF
    // ============================================

    @Test
    void addingWithoutACsrfTokenIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "add-no-token");

        mockMvc.perform(
            post(sections(lessonId))
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(titleJson("No token"))
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void reorderingWithoutACsrfTokenIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "reorder-no-token");
        String a = addSection(admin, lessonId, "A");

        mockMvc.perform(
            put(sections(lessonId) + "/order")
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(orderJson(a))
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void deletingWithoutACsrfTokenIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "delete-no-token");
        String sectionId = addSection(admin, lessonId, "A");

        mockMvc.perform(
            delete(sections(lessonId) + "/" + sectionId)
                .session(admin)
        )
        .andExpect(status().isForbidden());
    }

    // ============================================
    // Add
    // ============================================

    @Test
    void theAdminCanAddSections() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-adds");
        addSection(admin, lessonId, "First");

        mockMvc.perform(
            post(sections(lessonId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(titleJson("Second"))
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").isNotEmpty())
        .andExpect(jsonPath("$.title").value("Second"))
        .andExpect(jsonPath("$.displayOrder").value(1));
    }

    @Test
    void aSectionCanBeAddedWithoutATitle() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "add-no-title");

        mockMvc.perform(
            post(sections(lessonId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.title").doesNotExist());
    }

    @Test
    void aTitleLongerThan120CharactersIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "add-long-title");

        mockMvc.perform(
            post(sections(lessonId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(titleJson("a".repeat(121)))
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.title[0]")
            .value("Section title must be at most 120 characters"));
    }

    // ============================================
    // Rename
    // ============================================

    @Test
    void theAdminCanRenameASection() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-renames");
        String sectionId = addSection(admin, lessonId, "Old");

        mockMvc.perform(
            put(sections(lessonId) + "/" + sectionId)
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(titleJson("New"))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(sectionId))
        .andExpect(jsonPath("$.title").value("New"));
    }

    // ============================================
    // Reorder
    // ============================================

    @Test
    void theAdminCanReorderSections() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-reorders");
        String a = addSection(admin, lessonId, "A");
        String b = addSection(admin, lessonId, "B");

        mockMvc.perform(
            put(sections(lessonId) + "/order")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(orderJson(b, a))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].title").value("B"))
        .andExpect(jsonPath("$[0].displayOrder").value(0))
        .andExpect(jsonPath("$[1].title").value("A"))
        .andExpect(jsonPath("$[1].displayOrder").value(1));
    }

    @Test
    void anOrderThatDoesNotMatchTheSectionsIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "reorder-mismatch");
        String a = addSection(admin, lessonId, "A");
        addSection(admin, lessonId, "B");

        mockMvc.perform(
            put(sections(lessonId) + "/order")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(orderJson(a))
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value(
            "The sections have changed since this page loaded. Reload it and try again."
        ));
    }

    @Test
    void aMissingOrderIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "reorder-missing-list");

        mockMvc.perform(
            put(sections(lessonId) + "/order")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.sectionIds[0]").value("Section order is required"));
    }

    @Test
    void anEmptyIdInTheOrderIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "reorder-null-id");

        mockMvc.perform(
            put(sections(lessonId) + "/order")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"sectionIds\": [null]}")
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void anOrderWithAnIdThatIsNotAUuidIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "reorder-bad-id");

        mockMvc.perform(
            put(sections(lessonId) + "/order")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"sectionIds\": [\"not-an-id\"]}")
        )
        .andExpect(status().isBadRequest());
    }

    // ============================================
    // Delete
    // ============================================

    @Test
    void theAdminCanDeleteASection() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "admin-deletes");
        String sectionId = addSection(admin, lessonId, "Gone");

        mockMvc.perform(
            delete(sections(lessonId) + "/" + sectionId)
                .with(csrf())
                .session(admin)
        )
        .andExpect(status().isNoContent());

        // Deleting it again finds nothing.
        mockMvc.perform(
            delete(sections(lessonId) + "/" + sectionId)
                .with(csrf())
                .session(admin)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("Section not found."));
    }

    // ============================================
    // Unknown ID
    // ============================================

    @Test
    void anUnknownLessonIsRefused() throws Exception {
        mockMvc.perform(
            post(sections(UUID.randomUUID().toString()))
                .with(csrf())
                .session(loginAsAdmin())
                .contentType(MediaType.APPLICATION_JSON)
                .content(titleJson("Lost"))
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("Lesson not found."));
    }

    @Test
    void aSectionFromAnotherLessonIsNotFound() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "section-mine");
        String otherLessonId = createLesson(admin, "section-theirs");
        String theirs = addSection(admin, otherLessonId, "Theirs");

        mockMvc.perform(
            put(sections(lessonId) + "/" + theirs)
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(titleJson("Mine"))
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("Section not found."));
    }

    @Test
    void aSectionIdThatIsNotAUuidIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "section-bad-id");

        mockMvc.perform(
            delete(sections(lessonId) + "/not-an-id")
                .with(csrf())
                .session(admin)
        )
        .andExpect(status().isBadRequest());
    }

    // ============================================
    // Helpers
    // ============================================

    private String sections(String lessonId) {
        return LESSONS + "/" + lessonId + "/sections";
    }

    // Built with the ObjectMapper so any text is escaped correctly.
    private String titleJson(String title) {
        return objectMapper.createObjectNode().put("title", title).toString();
    }

    private String orderJson(String... sectionIds) {
        var node = objectMapper.createObjectNode();
        var list = node.putArray("sectionIds");
        for (String id : sectionIds) {
            list.add(id);
        }
        return node.toString();
    }

    private String createLesson(MockHttpSession admin, String slug) throws Exception {
        String response = mockMvc.perform(
            post(LESSONS)
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "Sections test",
                        "slug": "section-api-%s"
                    }
                    """.formatted(slug))
        )
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString();

        return idOf(response);
    }

    private String addSection(MockHttpSession admin, String lessonId, String title) throws Exception {
        String response = mockMvc.perform(
            post(sections(lessonId))
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(titleJson(title))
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
        String username = "sectionuser" + unique;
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
