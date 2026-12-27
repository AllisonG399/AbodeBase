package com.abodebase.api.auth.exception;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Turns the auth domain's own errors into ProblemDetail replies (ADR-0008).
 *
 * Spring uses the first advice that has any matching handler, and
 * GlobalExceptionHandler catches every Exception. This advice must be asked
 * first, or a rate limit would reach the visitor as a 500 and be reported to
 * Sentry as a crash.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AuthExceptionHandler {

    // ============================================
    // Login Rate Limit
    // ============================================

    @ExceptionHandler(LoginRateLimitException.class)
    public ProblemDetail handleLoginRateLimit(
        LoginRateLimitException exception
    ) {
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.TOO_MANY_REQUESTS,
            exception.getMessage()
        );
    }

    // ============================================
    // Registration Rate Limit
    // ============================================

    @ExceptionHandler(RegistrationRateLimitException.class)
    public ProblemDetail handleRegistrationRateLimit(
        RegistrationRateLimitException exception
    ) {
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.TOO_MANY_REQUESTS,
            exception.getMessage()
        );
    }

    // ============================================
    // Registration Closed
    // ============================================

    @ExceptionHandler(RegistrationClosedException.class)
    public ProblemDetail handleRegistrationClosedException(
        RegistrationClosedException exception
    ) {
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.FORBIDDEN,
            exception.getMessage()
        );
    }

    // ============================================
    // Unauthorized
    // ============================================

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthenticationFailure(
        AuthenticationException exception
    ) {
        // Same message for every cause, so it never reveals which accounts exist.
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.UNAUTHORIZED,
            "Incorrect username, email or password."
        );
    }
}
