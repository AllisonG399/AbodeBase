package com.abodebase.api.auth.config;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests Include:
 * API Document Is Refused When Switched Off
 * Swagger UI Is Refused When Switched Off
 */
@SpringBootTest(
    properties = {
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false"
    }
)
@AutoConfigureMockMvc
class ApiDocsClosedTest {

    @Autowired
    private MockMvc mockMvc;


    // ============================================
    // Docs Switched Off, as When Hosted
    // ============================================

    @Test
    void apiDocumentIsRefusedWhenSwitchedOff() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void swaggerUiIsRefusedWhenSwitchedOff() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
            .andExpect(status().isUnauthorized());
    }
}
