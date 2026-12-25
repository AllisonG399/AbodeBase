package com.abodebase.api.content.dto;

import com.abodebase.api.content.entity.Area;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class LessonRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Title must be at most 120 characters")
    private String title;

    @NotBlank(message = "Web address is required")
    @Size(max = 80, message = "Web address must be at most 80 characters")
    @Pattern(
        regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
        message = "Use only lowercase letters, numbers and single hyphens"
    )
    private String slug;

    @Size(max = 160, message = "\"In short\" must be at most 160 characters")
    private String summary;

    private Area area;

    @Size(max = 5, message = "Choose at most 5 languages and tools")
    private List<
        @NotBlank(message = "A language or tool can't be empty")
        @Size(max = 40, message = "Each language or tool must be at most 40 characters")
        @Pattern(
            regexp = "^[A-Za-z0-9 +#.\\-]+$",
            message = "Use only letters, numbers, spaces and + # . -"
        )
        String> topics = new ArrayList<>();

    // ============================================
    // Getters and Setters
    // ============================================

    // Title
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    // Slug
    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    // Summary
    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    // Area
    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }

    // Topics
    public List<String> getTopics() {
        return topics;
    }

    // A missing or null list means "no topics", never a crash in the service.
    public void setTopics(List<String> topics) {
        this.topics = topics == null ? new ArrayList<>() : topics;
    }
}
