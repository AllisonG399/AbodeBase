package com.abodebase.api.content.controller;

import com.abodebase.api.content.dto.BlockLayoutRequest;
import com.abodebase.api.content.dto.BlockRequest;
import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.LessonContentResponse;
import com.abodebase.api.content.service.BlockService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * A lesson's blocks in the editor (ADR-0017). Everything under /api/admin
 * requires the ADMIN role (SecurityConfig); the rules live in BlockService.
 *
 * Blocks are edited and deleted at /blocks/{blockId} without their section,
 * because a block keeps its ID when it moves to another section.
 */
@RestController
@RequestMapping("/api/admin/lessons/{lessonId}")
public class AdminBlockController {

    private final BlockService blockService;

    public AdminBlockController(
        BlockService blockService
    ) {
        this.blockService = blockService;
    }

    // ============================================
    // Read
    // ============================================

    // Every draft section with its blocks, in order: what the editor loads.
    @GetMapping("/content")
    public ResponseEntity<LessonContentResponse> getContent(
        @PathVariable UUID lessonId
    ) {

        return ResponseEntity.ok(
            blockService.getContent(lessonId)
        );
    }

    // ============================================
    // Add and Edit
    // ============================================

    // A new block goes at the end of the section.
    @PostMapping("/sections/{sectionId}/blocks")
    public ResponseEntity<BlockResponse> addBlock(
        @PathVariable UUID lessonId,
        @PathVariable UUID sectionId,
        @Valid @RequestBody BlockRequest request
    ) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(blockService.addBlock(lessonId, sectionId, request));
    }

    @PutMapping("/blocks/{blockId}")
    public ResponseEntity<BlockResponse> editBlock(
        @PathVariable UUID lessonId,
        @PathVariable UUID blockId,
        @Valid @RequestBody BlockRequest request
    ) {

        return ResponseEntity.ok(
            blockService.editBlock(lessonId, blockId, request)
        );
    }

    // ============================================
    // Reorder
    // ============================================

    // Where every block sits after a drag, in one request, so a move between
    // sections can never stop halfway. Answers with the whole new layout.
    // A fixed path always wins over /blocks/{blockId}, so "order" is never read as an ID.
    @PutMapping("/blocks/order")
    public ResponseEntity<LessonContentResponse> reorderBlocks(
        @PathVariable UUID lessonId,
        @Valid @RequestBody BlockLayoutRequest request
    ) {

        return ResponseEntity.ok(
            blockService.reorderBlocks(lessonId, request)
        );
    }

    // ============================================
    // Delete
    // ============================================

    @DeleteMapping("/blocks/{blockId}")
    public ResponseEntity<Void> deleteBlock(
        @PathVariable UUID lessonId,
        @PathVariable UUID blockId
    ) {

        blockService.deleteBlock(lessonId, blockId);
        return ResponseEntity.noContent().build();
    }
}
