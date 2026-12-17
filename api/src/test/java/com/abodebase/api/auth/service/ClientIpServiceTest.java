package com.abodebase.api.auth.service;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientIpServiceTest {

    private static final String SECRET = "test-secret";
    private static final String CONNECTION_IP = "10.0.0.1";
    private static final String VISITOR_IP = "203.0.113.7";

    private final ClientIpService clientIpService =
        new ClientIpService(SECRET);

    @Test
    void visitorIpIsUsedWithCorrectSecret() {
        assertEquals(
            VISITOR_IP,
            clientIpService.getClientIp(requestWithSecret(SECRET))
        );
    }

    @Test
    void visitorIpIsIgnoredWithWrongSecret() {
        assertEquals(
            CONNECTION_IP,
            clientIpService.getClientIp(requestWithSecret("wrong"))
        );
    }

    @Test
    void visitorIpIsIgnoredWithoutSecret() {
        assertEquals(
            CONNECTION_IP,
            clientIpService.getClientIp(requestWithSecret(null))
        );
    }

    @Test
    void visitorIpIsIgnoredWhenNoSecretIsConfigured() {
        assertEquals(
            CONNECTION_IP,
            new ClientIpService("").getClientIp(requestWithSecret(""))
        );
    }

    private MockHttpServletRequest requestWithSecret(String secret) {

        MockHttpServletRequest request = new MockHttpServletRequest();

        request.setRemoteAddr(CONNECTION_IP);
        request.addHeader("X-Client-IP", VISITOR_IP);

        if (secret != null) {
            request.addHeader("X-Proxy-Secret", secret);
        }

        return request;
    }
}
