package com.abodebase.api.common.service;

import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import com.abodebase.api.common.config.RequestIdFilter;

import io.sentry.Sentry;

/**
 * Sends an unexpected error to Sentry (ADR-0014). Does nothing when no DSN is set.
 */
@Service
public class ErrorReporter {

    public void report(Throwable error) {
        String requestId = MDC.get(RequestIdFilter.LOG_KEY);

        Sentry.captureException(error, scope -> {
            if (requestId != null) {
                scope.setTag(RequestIdFilter.LOG_KEY, requestId);
            }
        });
    }
}
