package com.abodebase.api.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class ClientIpService {

    private final String proxySecret;

    public ClientIpService(
        @Value("${abodebase.proxy.secret:}") String proxySecret
    ) {
        this.proxySecret = proxySecret;
    }

    // ============================================
    // Get Client IP
    // ============================================

    public String getClientIp(HttpServletRequest request) {

        String clientIp = request.getHeader("X-Client-IP");

        if (clientIp == null || clientIp.isBlank() || !hasValidSecret(request)) {
            return request.getRemoteAddr();
        }

        return clientIp.trim();
    }

    // ============================================
    // Check Proxy Secret
    // ============================================

    private boolean hasValidSecret(HttpServletRequest request) {

        String secret = request.getHeader("X-Proxy-Secret");

        if (proxySecret.isBlank() || secret == null) {
            return false;
        }

        return MessageDigest.isEqual(
            proxySecret.getBytes(StandardCharsets.UTF_8),
            secret.getBytes(StandardCharsets.UTF_8)
        );
    }
}