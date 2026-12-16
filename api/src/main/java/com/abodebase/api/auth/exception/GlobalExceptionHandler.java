package com.abodebase.api.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ============================================
    // Bad Request
    // ============================================

    @ExceptionHandler(BadRequestException.class)
    public ProblemDetail handleBadRequestException(
        BadRequestException exception
    ) {
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            exception.getMessage()
        );
    }

    // ============================================
    // Login Rate Limit
    // ============================================

    @ExceptionHandler(LoginRateLimitException.class)
    public ResponseEntity<String> handleLoginRateLimit(
        LoginRateLimitException exception
    ) {
        return ResponseEntity
            .status(HttpStatus.TOO_MANY_REQUESTS)
            .body(exception.getMessage());
    }

    // ============================================
    // Registration Rate Limit
    // ============================================

    @ExceptionHandler(RegistrationRateLimitException.class)
    public ResponseEntity<String> handleRegistrationRateLimit(
        RegistrationRateLimitException exception
    ) {
        return ResponseEntity
            .status(HttpStatus.TOO_MANY_REQUESTS)
            .body(exception.getMessage());
    }
}
