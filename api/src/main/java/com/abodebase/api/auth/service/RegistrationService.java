package com.abodebase.api.auth.service;

import com.abodebase.api.auth.dto.RegisterRequest;
import com.abodebase.api.auth.entity.Role;
import com.abodebase.api.auth.entity.User;
import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.auth.exception.RegistrationClosedException;
import com.abodebase.api.auth.repository.RoleRepository;
import com.abodebase.api.auth.repository.UserRepository;
import com.abodebase.api.auth.validation.UsernameValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsernameValidator usernameValidator;
    private final boolean registrationEnabled;

    // ============================================
    // Constructor
    // ============================================

    public RegistrationService(
        UserRepository userRepository,
        RoleRepository roleRepository,
        PasswordEncoder passwordEncoder,
        UsernameValidator usernameValidator,
        @Value("${abodebase.registration.enabled:false}") boolean registrationEnabled
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.usernameValidator = usernameValidator;
        this.registrationEnabled = registrationEnabled;
    }

    // ============================================
    // Register User
    // ============================================

    public User register(RegisterRequest request) {

        // Checked first, so a closed endpoint never reveals which
        // usernames or emails are already taken
        if (!registrationEnabled) {
            throw new RegistrationClosedException(
                "Registration is currently closed."
            );
        }

        String username =
            usernameValidator.validateAndNormalize(
                request.getUsername()
            );

        String email =
            request.getEmail().trim().toLowerCase();

        if (userRepository.findByUsernameIgnoreCase(username).isPresent()) {
            throw new BadRequestException(
                "Username is already taken."
            );
        }

        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new BadRequestException(
                "Email is already registered."
            );
        }

        Role userRole = roleRepository.findByName("USER")
            .orElseThrow(() -> new IllegalStateException(
                "USER role was not found in the database."
            ));

        User user = new User();

        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(
            passwordEncoder.encode(request.getPassword())
        );
        user.setEnabled(true);
        user.getRoles().add(userRole);

        return userRepository.save(user);
    }
}
