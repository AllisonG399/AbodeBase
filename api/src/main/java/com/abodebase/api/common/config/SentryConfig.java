package com.abodebase.api.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.sentry.SentryOptions;
import io.sentry.protocol.Request;

/**
 * Removes request details from every Sentry event before it is sent (ADR-0014).
 * Headers carry the proxy secret and the visitor's address, so none are kept.
 */
@Configuration
public class SentryConfig {

    @Bean
    public SentryOptions.BeforeSendCallback removeRequestDetails() {
        return (event, hint) -> {
            Request request = event.getRequest();

            if (request != null) {
                request.setHeaders(null);
                request.setCookies(null);
                request.setData(null);
                request.setQueryString(null);
                request.setEnvs(null);
            }

            event.setUser(null);
            return event;
        };
    }
}
