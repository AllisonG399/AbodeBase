package com.abodebase.api.auth.config;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests Include:
 * Unknown Path Is Refused When Signed Out
 * Unknown Path Is Refused When Signed In
 * Actuator Info Is Refused
 * Health Check Is Public
 * API Document Is Public When Switched On
 */
@SpringBootTest
@AutoConfigureMockMvc
class DenyByDefaultTest {

    @Autowired
    private MockMvc mockMvc;


    // ============================================
    // Paths Nobody Listed
    // ============================================

    @Test
    void unknownPathIsRefusedWhenSignedOut() throws Exception {
        // Signed out, so Spring asks the visitor to sign in first.
        mockMvc.perform(get("/nowhere"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void unknownPathIsRefusedWhenSignedIn() throws Exception {
        // Signing in does not open a path that no rule lists.
        mockMvc.perform(get("/nowhere").with(user("learner")))
            .andExpect(status().isForbidden());
    }

    @Test
    void actuatorInfoIsRefused() throws Exception {
        // Exposed in application.yaml, but not listed as public.
        mockMvc.perform(get("/actuator/info"))
            .andExpect(status().isUnauthorized());
    }


    // ============================================
    // Paths Listed as Public
    // ============================================

    @Test
    void healthCheckIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk());
    }

    @Test
    void apiDocumentIsPublicWhenSwitchedOn() throws Exception {
        // The test settings switch the API document on.
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk());
    }
}
