package com.abodebase.api.common.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests include:
 * Email Keeps First Letter and Domain
 * One Letter Email Keeps that Letter
 * Username is Kept as Typed
 * Null is Shown as None
 * Blank is Shown as None
 */
class LogMaskingTest {
    
    @Test
    void emailKeepsFirstLetterAndDomain() {
        assertEquals("a***@example.com", LogMasking.mask("alice@example.com"));
    }

    @Test
    void oneLetterEmailKeepsThatLetter() {
        assertEquals("a***@example.com", LogMasking.mask("a@example.com"));
    }

    @Test
    void usernameIsKeptAsTyped() {
        assertEquals("alice", LogMasking.mask("alice"));
    }

    @Test
    void nullIsShownAsNone() {
        assertEquals("(none)", LogMasking.mask(null));
    }

    @Test
    void blankIsShownAsNone() {
        assertEquals("(none)", LogMasking.mask(" "));
    }
}
