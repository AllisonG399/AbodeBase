package com.abodebase.api.auth.config;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Runs against the real server, because MockMvc never goes through
 * Spring's error reply, so it cannot see what deny by default does there.
 *
 * Tests Include:
 * A Rejected Request Keeps Its Real Status
 */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class ErrorReplyTest {

    @LocalServerPort
    private int port;


    // ============================================
    // A Rejected Request Keeps Its Real Status
    // ============================================

    @Test
    void rejectedRequestKeepsItsRealStatus()
        throws IOException, InterruptedException {

        // Spring Security's firewall refuses a semicolon in the path with a
        // 400, sent through the error reply. If the error reply were refused
        // too, the visitor would get a misleading 401 instead.
        HttpRequest request =
            HttpRequest.newBuilder(
                URI.create("http://localhost:" + port + "/api/auth/csrf;x=1")
            ).build();

        HttpResponse<String> response =
            HttpClient.newHttpClient().send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

        assertEquals(400, response.statusCode());
    }
}
