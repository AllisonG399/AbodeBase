package com.abodebase.api.common.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.abodebase.api.common.service.ErrorReporter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Checks that only unexpected errors are sent to Sentry (ADR-0014).
 *
 * Tests Include:
 * Unexpected Error Is Reported
 * Bad Request Is Not Reported
 * An Upload Too Large Gets A Plain Message
 */
class GlobalExceptionHandlerTest {

    private final ErrorReporter errorReporter = mock(ErrorReporter.class);
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler(errorReporter);

    // ============================================
    // Unexpected Error Is Reported
    // ============================================

    @Test
    void unexpectedErrorIsReported() {
        RuntimeException error = new RuntimeException("boom");

        ProblemDetail problem = handler.handleUnexpectedError(error);

        assertThat(problem.getStatus()).isEqualTo(500);
        verify(errorReporter).report(error);
    }

    // ============================================
    // Bad Request Is Not Reported
    // ============================================

    @Test
    void badRequestIsNotReported() {
        handler.handleBadRequestException(new BadRequestException("Fix this field."));

        verify(errorReporter, never()).report(any());
    }

    // ============================================
    // An Upload Too Large Gets A Plain Message
    // ============================================

    // MockMvc never applies the multipart size limits, so the reply is checked here.
    @Test
    void anUploadTooLargeGetsAPlainMessageAndIsNotReported() {
        ResponseEntity<Object> reply = handler.handleMaxUploadSizeExceededException(
            new MaxUploadSizeExceededException(4 * 1024 * 1024),
            new HttpHeaders(),
            HttpStatus.CONTENT_TOO_LARGE,
            null
        );

        assertThat(reply.getStatusCode()).isEqualTo(HttpStatus.CONTENT_TOO_LARGE);
        assertThat(((ProblemDetail) reply.getBody()).getDetail()).isEqualTo("Choose a file of 4 MB or less.");
        verify(errorReporter, never()).report(any());
    }
}
