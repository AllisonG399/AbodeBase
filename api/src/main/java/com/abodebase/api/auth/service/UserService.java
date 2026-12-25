package com.abodebase.api.auth.service;

import com.abodebase.api.auth.dto.AdminUserResponse;
import com.abodebase.api.auth.dto.CurrentUserResponse;
import com.abodebase.api.auth.entity.User;
import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserSessionService userSessionService;

    public UserService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        UserSessionService userSessionService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userSessionService = userSessionService;
    }

    // Get User by Id
    public AdminUserResponse getUserById(UUID id) {
        return toResponse(findUser(id));
    }

    // Get the Current User
    public CurrentUserResponse getCurrentUser(String email) {

        User user = getUserByEmail(email);

        return new CurrentUserResponse(
            user.getUsername(),
            user.getEmail(),
            roleNames(user),
            user.getDeletionRequestedAt()
        );
    }

    // Find User by Id (entity, for use inside this service)
    private User findUser(UUID id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new BadRequestException(
                "User not found."
            ));
    }

    // Get User by Email
    private User getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() ->
                new BadRequestException("User not found.")
            );
    }

    // Request Account Deletion - Hard deletes at 30 days
    public void requestAccountDeletion(
        String email,
        String password
    ) {
        User user = getUserByEmail(email);

        preventAdminDeletion(user);

        if (!passwordEncoder.matches(
            password,
            user.getPasswordHash()
        )) {
            throw new BadRequestException(
                "Invalid password."
            );
        }

        user.setDeletionRequestedAt(LocalDateTime.now());

        userRepository.save(user);
        log.info("Account deletion requested for user {}", user.getId());
    }

    // Permanently Delete User
    public void permanentlyDeleteUser(
        String email,
        String password
    ) {
        User user = getUserByEmail(email);

        preventAdminDeletion(user);

        if (!passwordEncoder.matches(
            password,
            user.getPasswordHash()
        )) {
            throw new BadRequestException(
                "Invalid password."
            );
        }

        userRepository.delete(user);
        log.info("Account deleted now by user {}", user.getId());
    }

    // Recovery Method
    public void cancelAccountDeletion(String email) {
        User user = getUserByEmail(email);

        if (user.getDeletionRequestedAt() == null) {
            throw new BadRequestException(
                "Account is not pending deletion."
            );
        }

        user.setDeletionRequestedAt(null);

        userRepository.save(user);
        log.info("Account deletion cancelled for user {}", user.getId());
    }

    // Update Users Status - disabling also ends the user's sessions
    public AdminUserResponse updateUserStatus(UUID id, boolean enabled) {

        User user = findUser(id);

        // Prevent the sole admin from disabling their own account.
        if (!enabled && hasAdminRole(user)) {
            throw new BadRequestException(
                "The admin account cannot be disabled."
            );
        }

        user.setEnabled(enabled);

        User saved = userRepository.save(user);

        log.info("Admin set user {} enabled={}", saved.getId(), enabled);

        // Sessions are keyed by email, the session principal.
        if (!enabled) {
            userSessionService.expireUserSessions(saved.getEmail());
        }

        return toResponse(saved);
    }

    // Check Admin Role
    private boolean hasAdminRole(User user) {

        return user.getRoles()
            .stream()
            .anyMatch(role ->
                "ADMIN".equals(role.getName())
            );
    }

    // Get List of all Users
    public List<AdminUserResponse> getAllUsers() {
        return userRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    // Prevent Admin Deletion
    private void preventAdminDeletion(User user) {

        // Prevent the sole admin from deleting their own account
        if (hasAdminRole(user)) {
            throw new BadRequestException(
                "The admin account cannot be deleted."
            );
        }
    }

    // Convert to Admin Response
    private AdminUserResponse toResponse(User user) {

        return new AdminUserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.isEnabled(),
            roleNames(user),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }

    // Role Names
    private Set<String> roleNames(User user) {

        return user.getRoles()
            .stream()
            .map(role -> role.getName())
            .collect(Collectors.toSet());
    }
}
