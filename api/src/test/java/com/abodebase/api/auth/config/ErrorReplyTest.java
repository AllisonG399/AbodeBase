package com.abodebase.api.auth.config;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.abodebase.api.common.config.RequestIdFilter;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Runs against the real server, because MockMvc never goes through
 * Spring's error reply, so it cannot see what deny by default does there.
 *
 * Tests Include:
 * A Rejected Request Keeps Its Real Status
 * The Error Reply Keeps the Request's ID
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


    // ============================================
    // The Error Reply Keeps the Request's ID
    // ============================================

    @Test
    void errorReplyKeepsTheRequestsId()
        throws IOException, InterruptedException {

        // The error reply is a second pass through RequestIdFilter, which
        // must reuse the first pass's ID rather than make a new one.
        String sentId = UUID.randomUUID().toString();

        HttpRequest request =
            HttpRequest.newBuilder(
                URI.create("http://localhost:" + port + "/api/auth/csrf;x=1")
            )
            .header(RequestIdFilter.HEADER, sentId)
            .build();

        HttpResponse<String> response =
            HttpClient.newHttpClient().send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

        assertEquals(400, response.statusCode());
        assertEquals(
            sentId,
            response.headers().firstValue(RequestIdFilter.HEADER).orElseThrow()
        );
    }
}
