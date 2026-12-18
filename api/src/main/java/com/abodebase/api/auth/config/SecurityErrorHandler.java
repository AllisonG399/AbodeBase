package com.abodebase.api.auth.config;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.session.SessionInformationExpiredEvent;
import org.springframework.security.web.session.SessionInformationExpiredStrategy;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tools.jackson.databind.ObjectMapper;

@Component
public class SecurityErrorHandler
    implements AuthenticationEntryPoint, AccessDeniedHandler, SessionInformationExpiredStrategy {

    private final ObjectMapper objectMapper;

    public SecurityErrorHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // ============================================
    // Not Signed In - 401
    // ============================================

    @Override
    public void commence(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException exception
    ) throws IOException {
        writeError(
            response,
            HttpStatus.UNAUTHORIZED,
            "Please sign in to continue."
        );
    }

    // ============================================
    // Not Allowed - 403
    // ============================================

    @Override
    public void handle(
        HttpServletRequest request,
        HttpServletResponse response,
        AccessDeniedException exception
    ) throws IOException {
        writeError(
            response,
            HttpStatus.FORBIDDEN,
            "You are not allowed to do this."
        );
    }

    // ============================================
    // Session Ended - 401
    // ============================================

    @Override
    public void onExpiredSessionDetected(
        SessionInformationExpiredEvent event
    ) throws IOException {
        writeError(
            event.getResponse(),
            HttpStatus.UNAUTHORIZED,
            "Your session has ended. Please sign in again."
        );
    }

    // ============================================
    // Write JSON Response
    // ============================================

    private void writeError(
        HttpServletResponse response,
        HttpStatus status,
        String message
    ) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);

        objectMapper.writeValue(
            response.getOutputStream(),
            ProblemDetail.forStatusAndDetail(status, message)
        );
    }
}
