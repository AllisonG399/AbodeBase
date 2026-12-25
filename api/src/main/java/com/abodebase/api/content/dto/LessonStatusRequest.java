package com.abodebase.api.content.dto;

import com.abodebase.api.content.entity.LessonStatus;

import jakarta.validation.constraints.NotNull;

public class LessonStatusRequest {

    @NotNull(message = "Status is required")
    private LessonStatus status;

    // ============================================
    // Getters and Setters
    // ============================================

    public LessonStatus getStatus() {
        return status;
    }

    public void setStatus(LessonStatus status) {
        this.status = status;
    }
}
