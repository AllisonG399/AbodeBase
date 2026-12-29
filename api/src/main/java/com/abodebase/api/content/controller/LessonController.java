package com.abodebase.api.content.controller;

import com.abodebase.api.content.dto.LessonFiltersResponse;
import com.abodebase.api.content.dto.LessonSort;
import com.abodebase.api.content.dto.PageResponse;
import com.abodebase.api.content.dto.PublicLessonDetailResponse;
import com.abodebase.api.content.dto.PublicLessonResponse;
import com.abodebase.api.content.dto.Area;
import com.abodebase.api.content.service.PublicLessonService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Published lessons for everyone, signed in or not (ADR-0015). SecurityConfig
 * opens GET requests under /api/lessons; anything else there still needs a
 * session.
 */
@RestController
@RequestMapping("/api/lessons")
public class LessonController {

    private final PublicLessonService publicLessonService;

    public LessonController(
        PublicLessonService publicLessonService
    ) {
        this.publicLessonService = publicLessonService;
    }

    // ============================================
    // List
    // ============================================

    // One page of published lessons. area and topic narrow the list; sort is
    // NEWEST (default) or TITLE. Spring MVC checks the limits itself (no @Validated).
    @GetMapping
    public ResponseEntity<PageResponse<PublicLessonResponse>> listLessons(
        @RequestParam(required = false) Area area,
        @RequestParam(required = false)
        @Size(max = 60)
        @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$")
        String topic,
        @RequestParam(defaultValue = "NEWEST") LessonSort sort,
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size
    ) {

        return ResponseEntity.ok(
            publicLessonService.listLessons(area, topic, sort, page, size)
        );
    }

    // The choices for the Learn page's area and "Language or tool" filters.
    @GetMapping("/filters")
    public ResponseEntity<LessonFiltersResponse> getFilters() {

        return ResponseEntity.ok(
            publicLessonService.getFilters()
        );
    }

    // ============================================
    // One Lesson
    // ============================================

    @GetMapping("/{slug}")
    public ResponseEntity<PublicLessonDetailResponse> getLesson(
        @PathVariable
        @Size(max = 80)
        @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$")
        String slug
    ) {

        return ResponseEntity.ok(
            publicLessonService.getLesson(slug)
        );
    }
}
