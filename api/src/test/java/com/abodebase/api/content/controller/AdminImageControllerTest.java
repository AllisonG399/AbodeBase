package com.abodebase.api.content.controller;

import com.abodebase.api.auth.service.RegistrationRateLimitService;
import com.abodebase.api.content.service.ImageUploadLimiter;
import com.abodebase.api.content.service.image.ImageStorage;
import com.abodebase.api.content.service.image.StoredImage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks the upload endpoint over HTTP: who may use it, the form it takes and
 * what it sends back. The rules are in ImageServiceTest. The storage is a
 * mock, so nothing reaches Cloudinary. Each test is rolled back afterwards.
 *
 * Tests Include:
 * Who Can Use It
 * Missing CSRF
 * Upload
 * Invalid Input
 * Unknown ID
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminImageControllerTest {

    private static final String LESSONS = "/api/admin/lessons";

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0, 0, 0, 0};

    @MockitoBean
    private ImageStorage storage;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RegistrationRateLimitService registrationRateLimitService;

    @Autowired
    private ImageUploadLimiter uploadLimiter;

    @BeforeEach
    void resetLimits() {
        registrationRateLimitService.resetAllAttempts();
        uploadLimiter.reset();
    }

    // ============================================
    // Who Can Use It
    // ============================================

    @Test
    void aSignedOutVisitorCannotUpload() throws Exception {
        mockMvc.perform(multipart(imagesOf(UUID.randomUUID().toString())).file(png()).with(csrf()))
            .andExpect(status().isUnauthorized());
        verify(storage, never()).store(any());
    }

    @Test
    void aRegularUserCannotUpload() throws Exception {
        MockHttpSession user = loginAsNewUser();

        mockMvc.perform(
            multipart(imagesOf(UUID.randomUUID().toString())).file(png()).with(csrf()).session(user)
        )
        .andExpect(status().isForbidden());
        verify(storage, never()).store(any());
    }

    // ============================================
    // Missing CSRF
    // ============================================

    @Test
    void uploadingWithoutACsrfTokenIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "upload-no-csrf");

        mockMvc.perform(multipart(imagesOf(lessonId)).file(png()).session(admin))
            .andExpect(status().isForbidden());
        verify(storage, never()).store(any());
    }

    // ============================================
    // Upload
    // ============================================

    @Test
    void theAdminCanUploadAnImage() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "upload-image");
        when(storage.store(PNG)).thenReturn(new StoredImage(
            "abodebase/test/salt",
            "https://res.cloudinary.com/demo/image/upload/abodebase/test/salt.png",
            800,
            600,
            12_345
        ));

        mockMvc.perform(multipart(imagesOf(lessonId)).file(png()).with(csrf()).session(admin))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNotEmpty())
            .andExpect(jsonPath("$.url").value("https://res.cloudinary.com/demo/image/upload/abodebase/test/salt.png"))
            .andExpect(jsonPath("$.width").value(800))
            .andExpect(jsonPath("$.height").value(600));
    }

    // ============================================
    // Invalid Input
    // ============================================

    // Named and labelled as a PNG, but its bytes say otherwise.
    @Test
    void aFileThatIsNotAnImageIsRefusedWhateverItsName() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "upload-svg");
        MockMultipartFile svg = new MockMultipartFile(
            "file",
            "salt.png",
            "image/png",
            "<svg xmlns=\"http://www.w3.org/2000/svg\"><script/></svg>".getBytes()
        );

        mockMvc.perform(multipart(imagesOf(lessonId)).file(svg).with(csrf()).session(admin))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("Choose a PNG, JPEG or WebP image."));
    }

    @Test
    void aFormWithoutAFileIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "upload-no-file");

        mockMvc.perform(multipart(imagesOf(lessonId)).with(csrf()).session(admin))
            .andExpect(status().isBadRequest());
    }

    @Test
    void theUploadLimitAnswers429() throws Exception {
        MockHttpSession admin = loginAsAdmin();
        String lessonId = createLesson(admin, "upload-limit");
        for (int i = 0; i < 30; i++) {
            uploadLimiter.tryUpload();
        }

        mockMvc.perform(multipart(imagesOf(lessonId)).file(png()).with(csrf()).session(admin))
            .andExpect(status().isTooManyRequests())
            .andExpect(jsonPath("$.detail").value("That's a lot of uploads for one hour. Please try again later."));
        verify(storage, never()).store(any());
    }

    // ============================================
    // Unknown ID
    // ============================================

    @Test
    void anUnknownLessonIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();

        mockMvc.perform(
            multipart(imagesOf(UUID.randomUUID().toString())).file(png()).with(csrf()).session(admin)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("Lesson not found."));
    }

    @Test
    void aLessonIdThatIsNotAUuidIsRefused() throws Exception {
        MockHttpSession admin = loginAsAdmin();

        mockMvc.perform(multipart(imagesOf("not-an-id")).file(png()).with(csrf()).session(admin))
            .andExpect(status().isBadRequest());
    }

    // ============================================
    // Helpers
    // ============================================

    private String imagesOf(String lessonId) {
        return LESSONS + "/" + lessonId + "/images";
    }

    private static MockMultipartFile png() {
        return new MockMultipartFile("file", "salt.png", "image/png", PNG);
    }

    private String createLesson(MockHttpSession admin, String slug) throws Exception {
        String response = mockMvc.perform(
            post(LESSONS)
                .with(csrf())
                .session(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "Images test",
                        "slug": "image-api-%s"
                    }
                    """.formatted(slug))
        )
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(response).get("id").asString();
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
        String username = "imageuser" + unique;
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
