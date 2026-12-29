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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks the admin lesson endpoints over HTTP: who may use them, what they
 * accept and what they send back. Each test is rolled back afterwards.
 *
 * Tests Include:
 * Who Can Use It
 * Missing CSRF
 * Create
 * Invalid Input
 * List
 * Counts
 * Read One
 * Unknown ID
 * Edit
 * Status
 * Publish
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminLessonControllerTest {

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
    void aSignedOutVisitorCannotListLessons() throws Exception {
        mockMvc.perform(get(LESSONS))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.detail").value("Please sign in to continue."));
    }

    @Test
    void aRegularUserCannotListLessons() throws Exception {
        mockMvc.perform(get(LESSONS).session(loginAsNewUser()))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.detail").value("You are not allowed to do this."));
    }

    @Test
    void aRegularUserCannotCreateALesson() throws Exception {
        mockMvc.perform(
            post(LESSONS)
                .with(csrf())
                .session(loginAsNewUser())
                .contentType(MediaType.APPLICATION_JSON)
                .content(lessonJson("Sneaky", "sneaky"))
        )
        .andExpect(status().isForbidden());
    }

    // ============================================
    // Missing CSRF
    // ============================================

    @Test
    void creatingWithoutACsrfTokenIsRefused() throws Exception {
        mockMvc.perform(
            post(LESSONS)
                .session(loginAsAdmin())
                .contentType(MediaType.APPLICATION_JSON)
                .content(lessonJson("No token", "no-token"))
        )
        .andExpect(status().isForbidden());
    }

    @Test
    void changingStatusWithoutACsrfTokenIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String id = createLesson(admin, "No token", "no-token");

        mockMvc.perform(
            patch(LESSONS + "/" + id + "/status")
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"ARCHIVED\"}")
        )
        .andExpect(status().isForbidden());
    }

    // ============================================
    // Create
    // ============================================

    @Test
    void theAdminCanCreateALesson() throws Exception {
        String body = """
            {
                "title": "Hashing passwords",
                "slug": "hashing-passwords",
                "summary": "Store a hash, never the password itself.",
                "area": "BACK_END",
                "topics": ["Java", "Spring Boot"]
            }
            """;

        mockMvc.perform(
            post(LESSONS)
                .with(csrf())
                .session(loginAsAdmin())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.title").value("Hashing passwords"))
        .andExpect(jsonPath("$.slug").value("hashing-passwords"))
        .andExpect(jsonPath("$.area").value("BACK_END"))
        .andExpect(jsonPath("$.status").value("DRAFT"))
        .andExpect(jsonPath("$.topics[0]").value("Java"))
        .andExpect(jsonPath("$.topics[1]").value("Spring Boot"))
        .andExpect(jsonPath("$.publishedAt").isEmpty())
        .andExpect(jsonPath("$.document").doesNotExist());
    }

    // ============================================
    // Invalid Input
    // ============================================

    @Test
    void missingAndBadFieldsAreListedByField() throws Exception {
        String body = """
            {
                "title": "",
                "slug": "Not A Slug"
            }
            """;

        mockMvc.perform(
            post(LESSONS)
                .with(csrf())
                .session(loginAsAdmin())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.title[0]").value("Title is required"))
        .andExpect(jsonPath("$.errors.slug[0]")
            .value("Use only lowercase letters, numbers and single hyphens"));
    }

    @Test
    void moreThanFiveTopicsAreRefused() throws Exception {
        String body = """
            {
                "title": "Too many",
                "slug": "too-many",
                "topics": ["A", "B", "C", "D", "E", "F"]
            }
            """;

        mockMvc.perform(
            post(LESSONS)
                .with(csrf())
                .session(loginAsAdmin())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.topics[0]").value("Choose at most 5 languages and tools"));
    }

    @Test
    void anUnknownAreaIsRefused() throws Exception {
        String body = """
            {
                "title": "Odd area",
                "slug": "odd-area",
                "area": "COOKING"
            }
            """;

        mockMvc.perform(
            post(LESSONS)
                .with(csrf())
                .session(loginAsAdmin())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
        )
        .andExpect(status().isBadRequest());
    }

    // ============================================
    // List
    // ============================================

    @Test
    void theAdminCanListLessonsOnePageAtATime() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        createLesson(admin, "One", "one");
        createLesson(admin, "Two", "two");

        mockMvc.perform(get(LESSONS).param("size", "1").session(admin))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items.length()").value(1))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(1))
            .andExpect(jsonPath("$.totalItems").exists())
            .andExpect(jsonPath("$.totalPages").exists());
    }

    @Test
    void aPageLargerThanFiftyIsRefused() throws Exception {
        mockMvc.perform(get(LESSONS).param("size", "51").session(loginAsAdmin()))
            .andExpect(status().isBadRequest());
    }

    @Test
    void theAdminCanFilterByStatus() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        createLesson(admin, "Filter me", "filter-me");

        mockMvc.perform(get(LESSONS).param("status", "DRAFT").session(admin))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].slug").value("filter-me"))
            .andExpect(jsonPath("$.items[0].status").value("DRAFT"));
    }

    @Test
    void anUnknownStatusIsRefused() throws Exception {
        mockMvc.perform(get(LESSONS).param("status", "NOPE").session(loginAsAdmin()))
            .andExpect(status().isBadRequest());
    }

    @Test
    void aSearchLongerThanATitleIsRefused() throws Exception {
        mockMvc.perform(get(LESSONS).param("q", "a".repeat(121)).session(loginAsAdmin()))
            .andExpect(status().isBadRequest());
    }

    // ============================================
    // Counts
    // ============================================

    @Test
    void theAdminCanCountLessons() throws Exception {
        mockMvc.perform(get(LESSONS + "/counts").session(loginAsAdmin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.all").isNumber())
            .andExpect(jsonPath("$.draft").isNumber())
            .andExpect(jsonPath("$.published").isNumber())
            .andExpect(jsonPath("$.archived").isNumber());
    }

    @Test
    void aSignedOutVisitorCannotCountLessons() throws Exception {
        mockMvc.perform(get(LESSONS + "/counts"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void aRegularUserCannotCountLessons() throws Exception {
        mockMvc.perform(get(LESSONS + "/counts").session(loginAsNewUser()))
            .andExpect(status().isForbidden());
    }

    // ============================================
    // Read One
    // ============================================

    @Test
    void theAdminCanReadOneLesson() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String id = createLesson(admin, "Read me", "read-me");

        mockMvc.perform(get(LESSONS + "/" + id).session(admin))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Read me"));
    }

    // ============================================
    // Unknown ID
    // ============================================

    @Test
    void anUnknownLessonIdIsRefused() throws Exception {
        mockMvc.perform(get(LESSONS + "/" + UUID.randomUUID()).session(loginAsAdmin()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("Lesson not found."));
    }

    @Test
    void anIdThatIsNotAUuidIsRefused() throws Exception {
        mockMvc.perform(get(LESSONS + "/not-an-id").session(loginAsAdmin()))
            .andExpect(status().isBadRequest());
    }

    // ============================================
    // Edit
    // ============================================

    @Test
    void theAdminCanEditALesson() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String id = createLesson(admin, "Old title", "old-title");

        mockMvc.perform(
            put(LESSONS + "/" + id)
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(lessonJson("New title", "new-title"))
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("New title"))
        .andExpect(jsonPath("$.slug").value("new-title"));
    }

    // ============================================
    // Status
    // ============================================

    @Test
    void theAdminCanPublishALessonWithContent() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String id = createLesson(admin, "Ready", "ready");
        addContent(admin, id);

        mockMvc.perform(post(LESSONS + "/" + id + "/publish").with(csrf()).session(admin))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PUBLISHED"))
            .andExpect(jsonPath("$.publishedAt").isNotEmpty());
    }

    @Test
    void publishingListsEverythingMissing() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String body = """
            {
                "title": "Bare draft",
                "slug": "bare-draft"
            }
            """;
        String id = idOf(
            mockMvc.perform(
                post(LESSONS)
                    .with(csrf())
                    .session(admin)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body)
            )
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString()
        );

        mockMvc.perform(post(LESSONS + "/" + id + "/publish").with(csrf()).session(admin))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value(
                "Fix 3 things before publishing: add an \"In short\" sentence; choose an area; add a section."
            ));
    }

    @Test
    void publishingThroughTheStatusIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String id = createLesson(admin, "Status publish", "status-publish");

        mockMvc.perform(
            patch(LESSONS + "/" + id + "/status")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"PUBLISHED\"}")
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("Use Publish to publish a lesson."));
    }

    @Test
    void publishingWithoutACsrfTokenIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String id = createLesson(admin, "No token", "publish-no-token");

        mockMvc.perform(post(LESSONS + "/" + id + "/publish").session(admin))
            .andExpect(status().isForbidden());
    }

    @Test
    void aRegularUserCannotPublish() throws Exception {
        String id = createLesson(loginAsAdmin(), "Not yours", "publish-not-yours");

        mockMvc.perform(post(LESSONS + "/" + id + "/publish").with(csrf()).session(loginAsNewUser()))
            .andExpect(status().isForbidden());
    }

    @Test
    void publishingAnUnknownLessonIsRefused() throws Exception {
        mockMvc.perform(post(LESSONS + "/" + UUID.randomUUID() + "/publish").with(csrf()).session(loginAsAdmin()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("Lesson not found."));
    }

    @Test
    void aMissingStatusIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String id = createLesson(admin, "No status", "no-status");

        mockMvc.perform(
            patch(LESSONS + "/" + id + "/status")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.status[0]").value("Status is required"));
    }

    // ============================================
    // Helpers
    // ============================================

    // A lesson with everything publishing needs.
    private String lessonJson(String title, String slug) {
        return """
            {
                "title": "%s",
                "slug": "%s",
                "summary": "Ready to read.",
                "area": "BACK_END"
            }
            """.formatted(title, slug);
    }

    private String createLesson(MockHttpSession admin, String title, String slug) throws Exception {
        String response = mockMvc.perform(
            post(LESSONS)
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content(lessonJson(title, slug))
        )
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString();

        return idOf(response);
    }

    // One section with one heading: what publishing needs besides the details.
    private void addContent(MockHttpSession admin, String lessonId) throws Exception {
        String sectionId = idOf(
            mockMvc.perform(
                post(LESSONS + "/" + lessonId + "/sections")
                    .with(csrf())
                    .session(admin)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"title\": \"Section\"}")
            )
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString()
        );

        mockMvc.perform(
            post(LESSONS + "/" + lessonId + "/sections/" + sectionId + "/blocks")
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\": \"HEADING\", \"text\": \"Heading\"}")
        )
        .andExpect(status().isCreated());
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
        String username = "lessonuser" + unique;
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
