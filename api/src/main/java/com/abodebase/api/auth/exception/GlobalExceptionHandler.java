package com.abodebase.api.auth.exception;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(
        MethodArgumentNotValidException exception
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

        return problem;
    }
}
