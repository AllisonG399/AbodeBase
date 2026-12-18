package com.abodebase.api.auth;

import com.abodebase.api.auth.repository.UserRepository;
import com.abodebase.api.auth.service.RegistrationRateLimitService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests Include:
 * Registration is Refused When Closed
 */
@SpringBootTest(
    properties = "abodebase.registration.enabled=false"
)
@AutoConfigureMockMvc
class RegistrationClosedTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RegistrationRateLimitService registrationRateLimitService;

    @BeforeEach
    void resetRegistrationRateLimiter() {
        registrationRateLimitService.resetAllAttempts();
    }


    // ============================================
    // Registration Is Refused When Closed
    // ============================================

    @Test
    void registrationIsRefusedWhenClosed() throws Exception {

        String timestamp =
            String.valueOf(System.currentTimeMillis());

        String email =
            "closed" + timestamp + "@example.com";

        String requestBody = """
            {
                "username": "%s",
                "email": "%s",
                "password": "%s"
            }
            """.formatted(
            "closed" + timestamp,
            email,
            "Password123!"
        );

        // A missing CSRF token is also a 403, so the message proves
        // this 403 came from the registration setting
        mockMvc.perform(
            post("/api/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
        )
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.detail").value("Registration is currently closed."));

        assertTrue(
            userRepository.findByEmailIgnoreCase(email).isEmpty()
        );
    }

}
