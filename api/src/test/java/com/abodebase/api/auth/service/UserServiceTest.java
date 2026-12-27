package com.abodebase.api.auth.service;

import com.abodebase.api.auth.entity.Role;
import com.abodebase.api.auth.entity.User;
import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.auth.repository.UserRepository;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests Include:
 * Admin Cannot Request Account Deletion
 * Admin Cannot Permanently Delete Account
 * User Can Request Account Deletion
 * User Can Permanently Delete Account
 */
class UserServiceTest {

    private static final String ADMIN_EMAIL = "admin@example.com";
    private static final String USER_EMAIL = "learner@example.com";
    private static final String PASSWORD = "Password123!";
    private static final String PASSWORD_HASH = "hash";

    private UserRepository userRepository;
    private UserService userService;
    private User user;

    @BeforeEach
    void setUp() {

        userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        UserSessionService userSessionService = mock(UserSessionService.class);

        userService = new UserService(
            userRepository,
            passwordEncoder,
            userSessionService
        );

        User admin = createUser(ADMIN_EMAIL, "ADMIN");
        user = createUser(USER_EMAIL, "USER");

        when(userRepository.findByEmailIgnoreCase(ADMIN_EMAIL))
            .thenReturn(Optional.of(admin));

        when(userRepository.findByEmailIgnoreCase(USER_EMAIL))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(PASSWORD, PASSWORD_HASH))
            .thenReturn(true);
    }

    // =====================================================
    // Admin
    // =====================================================

    @Test
    void adminCannotRequestAccountDeletion() {

        BadRequestException exception = assertThrows(
            BadRequestException.class,
            () -> userService.requestAccountDeletion(ADMIN_EMAIL, PASSWORD)
        );

        assertEquals(
            "The admin account cannot be deleted.",
            exception.getMessage()
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void adminCannotPermanentlyDeleteAccount() {

        BadRequestException exception = assertThrows(
            BadRequestException.class,
            () -> userService.permanentlyDeleteUser(ADMIN_EMAIL, PASSWORD)
        );

        assertEquals(
            "The admin account cannot be deleted.",
            exception.getMessage()
        );

        verify(userRepository, never()).delete(any());
    }

    // =====================================================
    // Regular User
    // =====================================================

    @Test
    void userCanRequestAccountDeletion() {

        userService.requestAccountDeletion(USER_EMAIL, PASSWORD);

        assertNotNull(user.getDeletionRequestedAt());

        verify(userRepository).save(user);
    }

    @Test
    void userCanPermanentlyDeleteAccount() {

        userService.permanentlyDeleteUser(USER_EMAIL, PASSWORD);

        verify(userRepository).delete(user);
    }

    // =====================================================
    // Helpers
    // =====================================================

    private User createUser(String email, String roleName) {

        Role role = new Role();
        role.setName(roleName);

        User newUser = new User();
        newUser.setEmail(email);
        newUser.setPasswordHash(PASSWORD_HASH);
        newUser.getRoles().add(role);

        return newUser;
    }
}
