package com.abodebase.api.common.exception;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.abodebase.api.common.service.ErrorReporter;

/**
 * Turns errors that any domain can raise into ProblemDetail replies (ADR-0008):
 * bad requests, validation errors, and unexpected errors, which are reported to
 * Sentry (ADR-0014). A domain's own errors are handled in its own advice, such
 * as AuthExceptionHandler, which Spring asks first.
 */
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
    // Upload Too Large
    // ============================================

    // Refused before the file is read (spring.servlet.multipart). The base
    // class would answer "Maximum upload size exceeded".
    @Override
    protected ResponseEntity<Object> handleMaxUploadSizeExceededException(
        MaxUploadSizeExceededException exception,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.CONTENT_TOO_LARGE,
            "Choose a file of 4 MB or less."
        );
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE).body(problem);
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
