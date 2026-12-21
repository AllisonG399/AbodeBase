package com.abodebase.api.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public class CsrfTokenResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final String token;

    public CsrfTokenResponse(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }
}