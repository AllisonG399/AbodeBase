package com.abodebase.api.auth.config;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.env.Environment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests Include:
 * Session Cookie Is Secure
 * Session Cookie Is Http Only
 * Session Cookie Is Same Site Lax
 * Session Timeout Is Four Hours
 */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class SessionCookieTest {

    @LocalServerPort
    private int port;

    @Autowired
    private Environment environment;


    // ============================================
    // Helper: Get the Session Cookie
    // ============================================

    private String getSessionCookie()
        throws IOException, InterruptedException {

        HttpRequest request =
            HttpRequest.newBuilder(
                URI.create("http://localhost:" + port + "/api/auth/csrf")
            ).build();

        HttpResponse<String> response =
            HttpClient.newHttpClient().send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

        return response.headers()
            .firstValue("Set-Cookie")
            .orElseThrow();
    }


    // ============================================
    // Session Cookie Is Secure
    // ============================================

    @Test
    void sessionCookieIsSecure()
        throws IOException, InterruptedException {

        assertTrue(
            getSessionCookie().contains("Secure")
        );
    }


    // ============================================
    // Session Cookie Is Http Only
    // ============================================

    @Test
    void sessionCookieIsHttpOnly()
        throws IOException, InterruptedException {

        assertTrue(
            getSessionCookie().contains("HttpOnly")
        );
    }


    // ============================================
    // Session Cookie Is Same Site Lax
    // ============================================

    @Test
    void sessionCookieIsSameSiteLax()
        throws IOException, InterruptedException {

        assertTrue(
            getSessionCookie().contains("SameSite=Lax")
        );
    }


    // ============================================
    // Session Timeout Is Four Hours
    // ============================================

    @Test
    void sessionTimeoutIsFourHours() {

        assertEquals(
            Duration.ofHours(4),
            environment.getProperty(
                "server.servlet.session.timeout",
                Duration.class
            )
        );
    }

}
