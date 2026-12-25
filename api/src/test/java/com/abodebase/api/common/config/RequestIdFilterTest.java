package com.abodebase.api.common.config;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import org.slf4j.MDC;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests Include:
 * A Valid ID Is Kept
 * A Valid ID Is Stored Lowercase
 * An Invalid ID Is Replaced
 * A Missing ID Is Made
 * A Refused Request Has an ID
 * The ID Is on Log Lines Only During the Request
 */
@SpringBootTest
@AutoConfigureMockMvc
class RequestIdFilterTest {

    @Autowired
    private MockMvc mockMvc;


    // ============================================
    // Helper: Send a Request and Read Its ID
    // ============================================

    private String requestIdReturnedFor(String sentId) throws Exception {
        var request = get("/api/auth/csrf");

        if (sentId != null) {
            request.header(RequestIdFilter.HEADER, sentId);
        }

        return mockMvc.perform(request)
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getHeader(RequestIdFilter.HEADER);
    }

    /** Fails unless the value is a UUID. */
    private static void assertIsUuid(String value) {
        assertEquals(value, UUID.fromString(value).toString());
    }


    // ============================================
    // Reading the ID
    // ============================================

    @Test
    void validIdIsKept() throws Exception {
        String sent = UUID.randomUUID().toString();

        assertEquals(sent, requestIdReturnedFor(sent));
    }

    @Test
    void validIdIsStoredLowercase() throws Exception {
        String sent = UUID.randomUUID().toString();

        assertEquals(sent, requestIdReturnedFor(sent.toUpperCase()));
    }

    @Test
    void invalidIdIsReplaced() throws Exception {
        String returned = requestIdReturnedFor("not-an-id");

        assertNotEquals("not-an-id", returned);
        assertIsUuid(returned);
    }

    @Test
    void missingIdIsMade() throws Exception {
        assertIsUuid(requestIdReturnedFor(null));
    }

    @Test
    void refusedRequestHasAnId() throws Exception {
        // The filter runs before Spring Security, so a 401 carries an ID too.
        String returned = mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isUnauthorized())
            .andReturn()
            .getResponse()
            .getHeader(RequestIdFilter.HEADER);

        assertIsUuid(returned);
    }


    // ============================================
    // The ID on Log Lines
    // ============================================

    @Test
    void idIsOnLogLinesOnlyDuringTheRequest() throws Exception {
        String sent = UUID.randomUUID().toString();
        AtomicReference<String> seenDuringRequest = new AtomicReference<>();

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(RequestIdFilter.HEADER, sent);

        new RequestIdFilter().doFilter(
            request,
            new MockHttpServletResponse(),
            (req, res) -> seenDuringRequest.set(MDC.get(RequestIdFilter.LOG_KEY))
        );

        assertEquals(sent, seenDuringRequest.get());
        // Server threads are reused, so the ID must be gone afterwards.
        assertNull(MDC.get(RequestIdFilter.LOG_KEY));
    }
}
