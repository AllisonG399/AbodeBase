package com.abodebase.api.common.config;

import java.util.Map;

import org.junit.jupiter.api.Test;

import io.sentry.Hint;
import io.sentry.SentryEvent;
import io.sentry.protocol.Request;
import io.sentry.protocol.User;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks that no request details reach Sentry (ADR-0014, threat A8).
 *
 * Tests Include:
 * Request Details And User Are Removed
 */
class SentryConfigTest {

    // ============================================
    // Request Details And User Are Removed
    // ============================================

    @Test
    void requestDetailsAndUserAreRemoved() {
        Request request = new Request();
        request.setUrl("https://api.example.com/api/auth/login");
        request.setMethod("POST");
        request.setHeaders(Map.of(
            "X-Proxy-Secret", "not-for-sentry",
            "X-Client-IP", "203.0.113.7"
        ));
        request.setCookies("SESSION=abc");
        request.setData("{\"password\":\"NotSent123\"}");
        request.setQueryString("email=someone@example.com");

        User user = new User();
        user.setEmail("someone@example.com");

        SentryEvent event = new SentryEvent();
        event.setRequest(request);
        event.setUser(user);

        SentryEvent sent = new SentryConfig().removeRequestDetails().execute(event, new Hint());

        assertThat(sent.getRequest().getHeaders()).isNull();
        assertThat(sent.getRequest().getCookies()).isNull();
        assertThat(sent.getRequest().getData()).isNull();
        assertThat(sent.getRequest().getQueryString()).isNull();
        assertThat(sent.getUser()).isNull();

        // Kept, because they help find the bug and hold nothing personal.
        assertThat(sent.getRequest().getUrl()).isEqualTo("https://api.example.com/api/auth/login");
        assertThat(sent.getRequest().getMethod()).isEqualTo("POST");
    }
}
