package com.abodebase.api.auth.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.abodebase.api.common.exception.BadRequestException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests Include:
 * Valid Username is Accepted
 * Username is Normalized to Lowercase
 * Surrounding Whitespace is Removed
 * Null Username is Rejected
 * Blank Username is Rejected
 * Username Shorter than Three Characters is Rejected
 * Username Longer than Thirty Characters is Rejected
 * Username with Special Characters is Rejected
 * Reserved Username is Rejected
 * Reserved Username is Case Insensitive
 * Blocked Username is Rejected
 * Blocked Username is Case Insensitive
 * Blocked Username with Whitespace is Rejected
 */
class UsernameValidatorTest {

    private UsernameValidator usernameValidator;

    @BeforeEach
    void setUp() {
        usernameValidator = new UsernameValidator();
    }

    @Test
    void validUsernameIsAccepted() {

        String result =
            usernameValidator.validateAndNormalize("Allison399");

        assertEquals("allison399", result);
    }

    @Test
    void usernameIsNormalizedToLowercase() {

        String result =
            usernameValidator.validateAndNormalize("ALLISON399");

        assertEquals("allison399", result);
    }

    @Test
    void surroundingWhitespaceIsRemoved() {

        String result =
            usernameValidator.validateAndNormalize("  Allison399  ");

        assertEquals("allison399", result);
    }

    @Test
    void nullUsernameIsRejected() {

        BadRequestException exception =
            assertThrows(
                BadRequestException.class,
                () -> usernameValidator.validateAndNormalize(null)
            );

        assertEquals(
            "Username is required.",
            exception.getMessage()
        );
    }

    @Test
    void blankUsernameIsRejected() {

        BadRequestException exception =
            assertThrows(
                BadRequestException.class,
                () -> usernameValidator.validateAndNormalize("   ")
            );

        assertEquals(
            "Username is required.",
            exception.getMessage()
        );
    }

    @Test
    void usernameShorterThanThreeCharactersIsRejected() {

        assertThrows(
            BadRequestException.class,
            () -> usernameValidator.validateAndNormalize("ab")
        );
    }

    @Test
    void usernameLongerThanThirtyCharactersIsRejected() {

        assertThrows(
            BadRequestException.class,
            () -> usernameValidator.validateAndNormalize(
                "abcdefghijklmnopqrstuvwxyz12345"
            )
        );
    }

    @Test
    void usernameWithSpecialCharactersIsRejected() {

        assertThrows(
            BadRequestException.class,
            () -> usernameValidator.validateAndNormalize("allison_399")
        );
    }

    @Test
    void reservedUsernameIsRejected() {

        assertThrows(
            BadRequestException.class,
            () -> usernameValidator.validateAndNormalize("admin")
        );
    }

    @Test
    void reservedUsernameIsCaseInsensitive() {

        assertThrows(
            BadRequestException.class,
            () -> usernameValidator.validateAndNormalize("ADMIN")
        );
    }

    @Test
    void blockedUsernameIsRejected() {

        assertThrows(
            BadRequestException.class,
            () -> usernameValidator.validateAndNormalize("blockeduser")
        );
    }

    @Test
    void blockedUsernameIsCaseInsensitive() {

        assertThrows(
            BadRequestException.class,
            () -> usernameValidator.validateAndNormalize("BLOCKEDUSER")
        );
    }

    @Test
    void blockedUsernameWithWhitespaceIsRejected() {

        assertThrows(
            BadRequestException.class,
            () -> usernameValidator.validateAndNormalize("  blockeduser  ")
        );
    }
}
