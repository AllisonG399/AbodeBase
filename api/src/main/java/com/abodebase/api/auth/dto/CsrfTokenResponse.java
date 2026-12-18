package com.abodebase.api.auth.dto;

public class CsrfTokenResponse {

    private final String token;

    public CsrfTokenResponse(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }
}