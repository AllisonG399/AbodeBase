package com.abodebase.api.auth.config;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


/**
 * Checks the security headers the API sends (ADR-0013).
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityHeadersTest {

    @Autowired
    private MockMvc mockMvc;

    // =====
    // Helpers
    // =====

    /** Every header the API must send, so each test checks the same list. */
    private static ResultMatcher[] securityHeaders() {
        return new ResultMatcher[] {
            header().string("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'"),
            header().string("Strict-Transport-Security", "max-age=63072000"),
            header().string("Referrer-Policy", "no-referrer"),
            header().string("Permissions-Policy", "camera=(), microphone=(), geolocation=(), browsing-topics=()"),
            header().string("X-Content-Type-Options", "nosniff"),
            header().string("X-Frame-Options", "DENY"),
            header().string("Cache-Control", "no-cache, no-store, max-age=0, must-revalidate")
        };
    }

    // =====
    // Tests
    // =====

    @Test
    void successfulResponseHasSecurityHeaders() throws Exception {
        mockMvc.perform(get("/api/auth/csrf"))
            .andExpect(status().isOk())
            .andExpectAll(securityHeaders());
    }

    @Test
    void errorResponseHasSecurityHeaders() throws Exception {
        // Signed out, so Spring Security refuses it and SecurityErrorHandler answers.
        mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isUnauthorized())
            .andExpectAll(securityHeaders());
    }

    @Test
    void swaggerUiHasNoContentSecurityPolicy() throws Exception {
        // Swagger UI is off in tests, so this is refused; the policy is skipped by path, so the status doesn't matter.
        mockMvc.perform(get("/swagger-ui/index.html"))
            .andExpect(header().doesNotExist("Content-Security-Policy"));
    }
}