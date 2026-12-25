package com.abodebase.api.auth.exception;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.abodebase.api.common.service.ErrorReporter;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final ErrorReporter errorReporter;

    public GlobalExceptionHandler(ErrorReporter errorReporter) {
        this.errorReporter = errorReporter;
    }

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

    // ============================================
    // Validation
    // ============================================

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
        MethodArgumentNotValidException exception,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request
    ) {
        Map<String, List<String>> errors = new LinkedHashMap<>();

        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            errors
                .computeIfAbsent(error.getField(), field -> new ArrayList<>())
                .add(error.getDefaultMessage());
        }

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "Please check the highlighted fields."
        );

        problem.setProperty("errors", errors);

        return ResponseEntity.badRequest().body(problem);
    }

    // ============================================
    // Unexpected Error
    // ============================================

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedError(
        Exception exception
    ) {
        logger.error("Unexpected error", exception);

        errorReporter.report(exception);

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Something went wrong. Please try again later."
        );
    }
}
