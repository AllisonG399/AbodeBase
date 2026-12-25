package com.abodebase.api.auth.controller;

import com.abodebase.api.auth.dto.CsrfTokenResponse;
import com.abodebase.api.auth.dto.CurrentUserResponse;
import com.abodebase.api.auth.dto.LoginRequest;
import com.abodebase.api.auth.dto.RegisterRequest;
import com.abodebase.api.auth.exception.LoginRateLimitException;
import com.abodebase.api.auth.exception.RegistrationRateLimitException;
import com.abodebase.api.auth.service.RegistrationService;
import com.abodebase.api.auth.service.ClientIpService;
import com.abodebase.api.auth.service.LoginAttemptService;
import com.abodebase.api.auth.service.RegistrationRateLimitService;
import com.abodebase.api.auth.service.UserService;
import com.abodebase.api.common.validation.LogMasking;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.bind.annotation.*;




@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final RegistrationService registrationService;
    private final LoginAttemptService loginAttemptService;
    private final RegistrationRateLimitService registrationRateLimitService;
    private final UserService userService;
    private final SessionRegistry sessionRegistry;
    private final CsrfTokenRepository csrfTokenRepository;
    private final ClientIpService clientIpService;

    // ============================================
    // Constructor
    // ============================================

    public AuthController(
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            RegistrationService registrationService,
            LoginAttemptService loginAttemptService,
            RegistrationRateLimitService registrationRateLimitService,
            UserService userService,
            SessionRegistry sessionRegistry,
            CsrfTokenRepository csrfTokenRepository,
            ClientIpService clientIpService
    ) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.registrationService = registrationService;
        this.loginAttemptService = loginAttemptService;
        this.registrationRateLimitService = registrationRateLimitService;
        this.userService = userService;
        this.sessionRegistry = sessionRegistry;
        this.csrfTokenRepository = csrfTokenRepository;
        this.clientIpService = clientIpService;
    }


    // ============================================
    // Register
    // ============================================
    @PostMapping("/register")
    public ResponseEntity<Void> register(
        @Valid @RequestBody RegisterRequest request,
        HttpServletRequest httpRequest
    ) {

        String ipAddress =
            clientIpService.getClientIp(httpRequest);

        if (registrationRateLimitService.isBlocked(ipAddress)) {
            log.warn("Registration limit reached from {}", ipAddress);
            throw new RegistrationRateLimitException(
                "Too many registration attempts. Please try again later."
            );
        }

        registrationRateLimitService.recordRegistrationAttempt(
            ipAddress
        );

        registrationService.register(request);

        return ResponseEntity.status(201).build();
    }


    // ============================================
    // Login
    // ============================================

    @PostMapping("/login")
    public ResponseEntity<Void> login(
        @Valid @RequestBody LoginRequest request,
        HttpServletRequest httpRequest,
        HttpServletResponse httpResponse
    ) {

        String identifier = request.getIdentifier().trim().toLowerCase();
        String clientIp = clientIpService.getClientIp(httpRequest);
        String loginKey = identifier + ":" + clientIp;

        // Check whether this identifier/IP combination has reached the login attempt limit.
        if (loginAttemptService.isBlocked(loginKey)) {
            log.warn("Login limit reached for {} from {}", LogMasking.mask(identifier), clientIp);
            throw new LoginRateLimitException(
                "Too many login attempts. Please try again later."
            );
        }

        try {

            Authentication authentication =
                authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        identifier,
                        request.getPassword()
                    )
                );

            // Successful login clears previous failed attempts.
            loginAttemptService.resetAttempts(loginKey);

            // Change the session ID so one known before login stops working.
            if (httpRequest.getSession(false) != null) {
                httpRequest.changeSessionId();
            }

            // Remove the old CSRF token. The next request for one creates a new token.
            csrfTokenRepository.saveToken(null, httpRequest, httpResponse);

            var securityContext =
                org.springframework.security.core.context.SecurityContextHolder
                    .createEmptyContext();

            securityContext.setAuthentication(authentication);

            org.springframework.security.core.context.SecurityContextHolder
                .setContext(securityContext);

            securityContextRepository.saveContext(
                securityContext,
                httpRequest,
                httpResponse
            );

            sessionRegistry.registerNewSession(
                httpRequest.getSession().getId(),
                authentication.getPrincipal()
            );

            return ResponseEntity.ok().build();

        } catch (AuthenticationException exception) {

            // Authentication failed, so record the attempt
            loginAttemptService.recordFailedAttempt(loginKey);

            log.warn(
                "Failed login for {} from {}: {}",
                LogMasking.mask(identifier),
                clientIp,
                exception.getClass().getSimpleName()
            );

            throw exception;
        }
    }

    // ============================================
    // Current User
    // ============================================

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> getCurrentUser() {

        // The session principal is the user's email.
        Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

        return ResponseEntity.ok(
            userService.getCurrentUser(authentication.getName())
        );
    }

    // ============================================
    // CSRF Token
    // ============================================

    @GetMapping("/csrf")
    public ResponseEntity<CsrfTokenResponse> getCsrfToken(
        CsrfToken csrfToken
    ) {
        return ResponseEntity.ok(
            new CsrfTokenResponse(csrfToken.getToken())
        );
    }
}