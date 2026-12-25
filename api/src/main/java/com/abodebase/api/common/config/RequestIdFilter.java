package com.abodebase.api.common.config;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

import org.slf4j.MDC;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Gives every request an ID that appears on each log line it causes,
 * so one failure can be followed from the website to the API.
 *
 * The website sends the ID in X-Request-ID. Only a UUID is accepted, so
 * nobody can put their own text into the logs; anything else gets a new ID.
 * The ID is sent back in the response, so a visitor can quote it.
 *
 * Runs before Spring Security, so refused requests carry an ID too.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Request-ID";
    public static final String LOG_KEY = "requestId";

    private static final Pattern UUID_PATTERN = Pattern.compile(
        "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
    );


    // ============================================
    // Filter
    // ============================================

    /** Also run for Spring's error reply, so its log lines keep the request's ID. */
    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {

        String requestId = requestIdFrom(request);

        request.setAttribute(LOG_KEY, requestId);
        MDC.put(LOG_KEY, requestId);
        response.setHeader(HEADER, requestId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            // Server threads are reused, so the next request must not inherit this ID.
            MDC.remove(LOG_KEY);
        }
    }


    // ============================================
    // Helper: Read or Make the ID
    // ============================================

    private static String requestIdFrom(HttpServletRequest request) {
        // The error reply is a second pass through the filter: keep the first pass's ID.
        if (request.getAttribute(LOG_KEY) instanceof String earlier) {
            return earlier;
        }

        String sent = request.getHeader(HEADER);

        if (sent != null && UUID_PATTERN.matcher(sent).matches()) {
            return sent.toLowerCase();
        }

        return UUID.randomUUID().toString();
    }
}
