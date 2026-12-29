package com.abodebase.api.content.controller;

import com.abodebase.api.content.dto.AdminLessonResponse;
import com.abodebase.api.content.dto.LessonCountsResponse;
import com.abodebase.api.content.dto.LessonRequest;
import com.abodebase.api.content.dto.LessonStatus;
import com.abodebase.api.content.dto.LessonStatusRequest;
import com.abodebase.api.content.dto.PageResponse;
import com.abodebase.api.content.service.LessonService;
import com.abodebase.api.content.service.PublishService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * The admin's lesson library. Everything under /api/admin requires the ADMIN
 * role (SecurityConfig); the rules themselves live in LessonService.
 */
@RestController
@RequestMapping("/api/admin/lessons")
public class AdminLessonController {

    private final LessonService lessonService;
    private final PublishService publishService;

    public AdminLessonController(
        LessonService lessonService,
        PublishService publishService
    ) {
        this.lessonService = lessonService;
        this.publishService = publishService;
    }

    // ============================================
    // Read
    // ============================================

    // One page of lessons, newest change first. At most 50 a page.
    // Spring MVC checks @Min and @Max itself and answers 400. Don't add @Validated
    // to the class: that checks them another way, and a bad size becomes a 500.
    @GetMapping
    public ResponseEntity<PageResponse<AdminLessonResponse>> listLessons(
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size,
        @RequestParam(required = false) LessonStatus status,
        @RequestParam(required = false) @Size(max = 120) String q
    ) {

        return ResponseEntity.ok(
            lessonService.listLessons(page, size, status, q)
        );
    }

    // The numbers beside the library's status filter links.
    // A fixed path always wins over /{id}, so "counts" is never read as an ID.
    @GetMapping("/counts")
    public ResponseEntity<LessonCountsResponse> countLessons() {
        return ResponseEntity.ok(lessonService.countLessons());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminLessonResponse> getLesson(
        @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
            lessonService.getLesson(id)
        );
    }

    // ============================================
    // Create and Update
    // ============================================

    @PostMapping
    public ResponseEntity<AdminLessonResponse> createLesson(
        @Valid @RequestBody LessonRequest request
    ) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(lessonService.createLesson(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdminLessonResponse> updateLesson(
        @PathVariable UUID id,
        @Valid @RequestBody LessonRequest request
    ) {

        return ResponseEntity.ok(
            lessonService.updateLesson(id, request)
        );
    }

    // ============================================
    // Status
    // ============================================

    // Publish a draft, or "Publish changes" on a published lesson: checks the
    // content, then replaces the copy readers see (ADR-0006).
    @PostMapping("/{id}/publish")
    public ResponseEntity<AdminLessonResponse> publish(
        @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
            publishService.publish(id)
        );
    }

    // Unpublish, archive or restore. Publishing uses /publish instead.
    @PatchMapping("/{id}/status")
    public ResponseEntity<AdminLessonResponse> changeStatus(
        @PathVariable UUID id,
        @Valid @RequestBody LessonStatusRequest request
    ) {

        return ResponseEntity.ok(
            lessonService.changeStatus(id, request.getStatus())
        );
    }
}
