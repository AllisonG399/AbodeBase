package com.abodebase.api.common.validation;

/**
 * Hides most of an email before it is logged, so logs never hold a full address.
 * A username is kept as typed, because usernames are public.
 */
public final class LogMasking {

    private LogMasking() {
    }

    public static String mask(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return "(none)";
        }

        int at = identifier.indexOf('@');

        // No @ means a username: keep it.
        if (at < 0) {
            return identifier;
        }

        // Keep the first letter and the domain: a***@example.com
        String first = at > 0 ? identifier.substring(0, 1) : "";
        return first + "***" + identifier.substring(at);
    }
}
