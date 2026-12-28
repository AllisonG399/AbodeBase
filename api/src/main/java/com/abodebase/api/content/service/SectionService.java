package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.SectionOrderRequest;
import com.abodebase.api.content.dto.SectionRequest;
import com.abodebase.api.content.dto.SectionResponse;
import com.abodebase.api.content.entity.ContentDocument;
import com.abodebase.api.content.entity.ContentSection;
import com.abodebase.api.content.entity.Lesson;
import com.abodebase.api.content.repository.ContentSectionRepository;
import com.abodebase.api.content.repository.LessonRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The admin's rules for a lesson's sections (ADR-0004). Sections belong to the
 * lesson's content document, and their positions run 0, 1, 2... with no gaps,
 * so a new section goes at the position equal to the current count.
 *
 * These edit the draft only; readers see a change once the admin publishes
 * it (ADR-0006).
 */
@Service
public class SectionService {

    private static final int MAX_SECTIONS = 200;

    private static final String ORDER_MISMATCH =
        "The sections have changed since this page loaded. Reload it and try again.";

    private final LessonRepository lessonRepository;
    private final ContentSectionRepository sectionRepository;

    public SectionService(
        LessonRepository lessonRepository,
        ContentSectionRepository sectionRepository
    ) {
        this.lessonRepository = lessonRepository;
        this.sectionRepository = sectionRepository;
    }

    // ============================================
    // Write
    // ============================================

    @Transactional
    public SectionResponse addSection(UUID lessonId, SectionRequest request) {
        ContentDocument document = findLesson(lessonId).getDocument();

        long count = sectionRepository.countByDocumentId(document.getId());
        if (count >= MAX_SECTIONS) {
            throw new BadRequestException(
                "A lesson can have at most " + MAX_SECTIONS + " sections."
            );
        }

        ContentSection section = new ContentSection();
        section.setDocument(document);
        section.setTitle(cleanTitle(request.getTitle()));
        section.setDisplayOrder((int) count);

        return toResponse(sectionRepository.save(section));
    }

    // No save needed: the section is loaded in this transaction, so Hibernate
    // writes the new title when the transaction ends.
    @Transactional
    public SectionResponse renameSection(
        UUID lessonId,
        UUID sectionId,
        SectionRequest request
    ) {
        ContentSection section = findSection(lessonId, sectionId);
        section.setTitle(cleanTitle(request.getTitle()));
        return toResponse(section);
    }

    /**
     * Puts the lesson's sections in the order given. The list must name every
     * section of the lesson exactly once, so a stale editor (one that missed an
     * added or deleted section) is refused rather than leaving gaps.
     */
    @Transactional
    public List<SectionResponse> reorderSections(
        UUID lessonId,
        SectionOrderRequest request
    ) {
        UUID documentId = findLesson(lessonId).getDocument().getId();
        List<ContentSection> sections =
            sectionRepository.findByDocumentIdOrderByDisplayOrderAsc(documentId);

        Map<UUID, ContentSection> byId = new HashMap<>();
        for (ContentSection section : sections) {
            byId.put(section.getId(), section);
        }

        List<UUID> newOrder = request.getSectionIds();
        if (newOrder.size() != byId.size()
            || !new HashSet<>(newOrder).equals(byId.keySet())) {
            throw new BadRequestException(ORDER_MISMATCH);
        }

        List<SectionResponse> result = new ArrayList<>();
        for (int position = 0; position < newOrder.size(); position++) {
            ContentSection section = byId.get(newOrder.get(position));
            section.setDisplayOrder(position);
            result.add(toResponse(section));
        }
        return result;
    }

    /**
     * Deletes a section; the database removes its blocks with it (V4__ cascades
     * on section_id). The sections after it move up, so positions stay 0, 1,
     * 2... with no gaps, which addSection relies on.
     */
    @Transactional
    public void deleteSection(UUID lessonId, UUID sectionId) {
        ContentSection section = findSection(lessonId, sectionId);
        UUID documentId = section.getDocument().getId();

        sectionRepository.delete(section);

        int position = 0;
        for (ContentSection other :
            sectionRepository.findByDocumentIdOrderByDisplayOrderAsc(documentId)) {
            if (!other.getId().equals(sectionId)) {
                other.setDisplayOrder(position++);
            }
        }
    }

    // ============================================
    // Helpers
    // ============================================

    private Lesson findLesson(UUID id) {
        return lessonRepository.findById(id)
            .orElseThrow(() -> new BadRequestException("Lesson not found."));
    }

    /**
     * A section counts as found only inside the lesson named in the path, so
     * an ID from another lesson gets the same answer as an unknown one.
     */
    private ContentSection findSection(UUID lessonId, UUID sectionId) {
        UUID documentId = findLesson(lessonId).getDocument().getId();
        return sectionRepository.findById(sectionId)
            .filter(section -> section.getDocument().getId().equals(documentId))
            .orElseThrow(() -> new BadRequestException("Section not found."));
    }

    // A blank title counts as no title, so the publish check sees it as missing.
    private static String cleanTitle(String title) {
        if (title == null || title.isBlank()) {
            return null;
        }
        return title.trim();
    }

    private static SectionResponse toResponse(ContentSection section) {
        return new SectionResponse(
            section.getId(),
            section.getTitle(),
            section.getDisplayOrder()
        );
    }
}
