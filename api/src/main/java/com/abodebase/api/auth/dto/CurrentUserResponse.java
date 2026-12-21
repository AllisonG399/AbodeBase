package com.abodebase.api.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Set;

public class CurrentUserResponse {

    // ============================================
    // Fields
    // ============================================

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Set<String> roles;

    // Always sent; null unless the account is pending deletion.
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime deletionRequestedAt;


    // ============================================
    // Constructor
    // ============================================

    public CurrentUserResponse(
        String username,
        String email, 
        Set<String> roles,
        LocalDateTime deletionRequestedAt
    ) {
        this.username = username;
        this.email = email;
        this.roles = roles;
        this.deletionRequestedAt = deletionRequestedAt;
    }


    // ============================================
    // Getters
    // ============================================
    
    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public LocalDateTime getDeletionRequestedAt() {
        return deletionRequestedAt;
    }
}
