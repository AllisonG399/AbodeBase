package com.abodebase.api.content.controller;

import com.abodebase.api.content.dto.SectionOrderRequest;
import com.abodebase.api.content.dto.SectionRequest;
import com.abodebase.api.content.dto.SectionResponse;
import com.abodebase.api.content.service.SectionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * The sections of a lesson in the editor. Everything under /api/admin requires
 * the ADMIN role (SecurityConfig); the rules live in SectionService.
 */
@RestController
@RequestMapping("/api/admin/lessons/{lessonId}/sections")
public class AdminSectionController {

    private final SectionService sectionService;

    public AdminSectionController(
        SectionService sectionService
    ) {
        this.sectionService = sectionService;
    }

    // ============================================
    // Add and Rename
    // ============================================

    // A new section goes at the end of the lesson.
    @PostMapping
    public ResponseEntity<SectionResponse> addSection(
        @PathVariable UUID lessonId,
        @Valid @RequestBody SectionRequest request
    ) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(sectionService.addSection(lessonId, request));
    }

    @PutMapping("/{sectionId}")
    public ResponseEntity<SectionResponse> renameSection(
        @PathVariable UUID lessonId,
        @PathVariable UUID sectionId,
        @Valid @RequestBody SectionRequest request
    ) {

        return ResponseEntity.ok(
            sectionService.renameSection(lessonId, sectionId, request)
        );
    }

    // ============================================
    // Reorder
    // ============================================

    // A fixed path always wins over /{sectionId}, so "order" is never read as an ID.
    @PutMapping("/order")
    public ResponseEntity<List<SectionResponse>> reorderSections(
        @PathVariable UUID lessonId,
        @Valid @RequestBody SectionOrderRequest request
    ) {

        return ResponseEntity.ok(
            sectionService.reorderSections(lessonId, request)
        );
    }

    // ============================================
    // Delete
    // ============================================

    @DeleteMapping("/{sectionId}")
    public ResponseEntity<Void> deleteSection(
        @PathVariable UUID lessonId,
        @PathVariable UUID sectionId
    ) {

        sectionService.deleteSection(lessonId, sectionId);
        return ResponseEntity.noContent().build();
    }
}
