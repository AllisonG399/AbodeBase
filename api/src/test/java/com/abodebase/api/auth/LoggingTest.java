package com.abodebase.api.auth;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.abodebase.api.common.service.ErrorReporter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks that logs never hold passwords, tokens or full emails.
 *
 * Tests Include:
 * Failed Login Logs a Masked Email Only, and Sends Nothing to Sentry
 * Successful Login Logs No Secrets
 */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class LoggingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ErrorReporter errorReporter;


    // ============================================
    // Failed Login Logs a Masked Email Only
    // ============================================

    @Test
    void failedLoginLogsMaskedEmailOnly(CapturedOutput output) throws Exception {

        // Unique, so earlier runs never trip the login limit.
        String email = "leak" + System.currentTimeMillis() + "@example.com";
        String password = "NotLogged123";

        String requestBody = """
            {
                "identifier": "%s",
                "password": "%s"
            }
            """.formatted(email, password);

        mockMvc.perform(
            post("/api/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
        )
        .andExpect(status().isUnauthorized());

        assertThat(output.getOut())
            .contains("Failed login for l***@example.com")
            .doesNotContain(email)
            .doesNotContain(password);

        // A failed login is a visitor's mistake, not an error (ADR-0014).
        verify(errorReporter, never()).report(any());
    }


    // ============================================
    // Successful Login Logs No Secrets
    // ============================================

    @Test
    void successfulLoginLogsNoSecrets(CapturedOutput output) throws Exception {

        String email = System.getenv("ABODEBASE_ADMIN_EMAIL");
        String password = System.getenv("ABODEBASE_ADMIN_PASSWORD");

        MockHttpSession session = new MockHttpSession();

        // A real token, so the test can check that its value is never logged.
        String response = mockMvc.perform(
            get("/api/auth/csrf")
                .session(session)
        )
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString();

        String token = JsonPath.read(response, "$.token");

        String requestBody = """
            {
                "identifier": "%s",
                "password": "%s"
            }
            """.formatted(email, password);

        mockMvc.perform(
            post("/api/auth/login")
                .session(session)
                .header("X-CSRF-TOKEN", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
        )
        .andExpect(status().isOk());

        // A successful login writes no log line, so every check is "not there".
        assertThat(output.getOut())
            .doesNotContain(password)
            .doesNotContain(email)
            .doesNotContain(token);
    }
}