package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.BlockRequest;
import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.LessonContentResponse;
import com.abodebase.api.content.dto.SectionContentResponse;
import com.abodebase.api.content.entity.ContentBlock;
import com.abodebase.api.content.entity.ContentSection;
import com.abodebase.api.content.repository.ContentBlockRepository;
import com.abodebase.api.content.repository.ContentSectionRepository;
import com.abodebase.api.content.service.block.BlockHandler;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The admin's rules for a lesson's blocks (ADR-0004, ADR-0017). Each type's
 * own work is done by its BlockHandler, so this class never lists the types.
 * Positions inside a section run 0, 1, 2... with no gaps.
 *
 * These edit the draft only; readers see a change once the admin publishes
 * it (ADR-0006).
 */
@Service
public class BlockService {

    private static final int MAX_BLOCKS_PER_SECTION = 100;

    private final LessonContentLookup lookup;
    private final ContentSectionRepository sectionRepository;
    private final ContentBlockRepository blockRepository;
    private final Map<BlockType, BlockHandler> handlers = new EnumMap<>(BlockType.class);

    /**
     * Spring passes in every BlockHandler bean. A block type without one stops
     * the API from starting, so a new type can never be half added.
     */
    public BlockService(
        LessonContentLookup lookup,
        ContentSectionRepository sectionRepository,
        ContentBlockRepository blockRepository,
        List<BlockHandler> handlerList
    ) {
        this.lookup = lookup;
        this.sectionRepository = sectionRepository;
        this.blockRepository = blockRepository;

        for (BlockHandler handler : handlerList) {
            if (handlers.put(handler.type(), handler) != null) {
                throw new IllegalStateException("Two handlers for block type " + handler.type());
            }
        }
        for (BlockType type : BlockType.values()) {
            if (!handlers.containsKey(type)) {
                throw new IllegalStateException("No handler for block type " + type);
            }
        }
    }

    // ============================================
    // Read
    // ============================================

    // One query for the sections and one for every block, however many
    // sections there are.
    @Transactional(readOnly = true)
    public LessonContentResponse getContent(UUID lessonId) {
        UUID documentId = lookup.documentIdOf(lessonId);
        List<ContentSection> sectionList =
            sectionRepository.findByDocumentIdOrderByDisplayOrderAsc(documentId);

        Map<UUID, List<BlockResponse>> blocksBySection = new LinkedHashMap<>();
        for (ContentSection section : sectionList) {
            blocksBySection.put(section.getId(), new ArrayList<>());
        }
        for (ContentBlock block :
            blockRepository.findBySectionDocumentIdOrderByDisplayOrderAsc(documentId)) {
            blocksBySection.get(block.getSection().getId()).add(toResponse(block));
        }

        List<SectionContentResponse> sections = new ArrayList<>();
        for (ContentSection section : sectionList) {
            sections.add(new SectionContentResponse(
                section.getId(),
                section.getTitle(),
                section.getDisplayOrder(),
                blocksBySection.get(section.getId())
            ));
        }
        return new LessonContentResponse(sections);
    }

    // ============================================
    // Write
    // ============================================

    @Transactional
    public BlockResponse addBlock(UUID lessonId, UUID sectionId, BlockRequest request) {
        ContentSection section = lookup.findSection(lessonId, sectionId);

        long count = blockRepository.countBySectionId(section.getId());
        if (count >= MAX_BLOCKS_PER_SECTION) {
            throw new BadRequestException(
                "A section can have at most " + MAX_BLOCKS_PER_SECTION + " blocks."
            );
        }

        ContentBlock block = handlerFor(request.getType()).create(request);
        block.setSection(section);
        block.setDisplayOrder((int) count);

        return toResponse(blockRepository.save(block));
    }

    // No save needed: the block is loaded in this transaction, so Hibernate
    // writes the changes when the transaction ends.
    @Transactional
    public BlockResponse editBlock(UUID lessonId, UUID blockId, BlockRequest request) {
        ContentBlock block = lookup.findBlock(lessonId, blockId);
        if (block.getType() != request.getType()) {
            throw new BadRequestException(
                "A block's type can't be changed. Delete it and add a new one."
            );
        }

        handlerFor(block.getType()).update(block, request);
        return toResponse(block);
    }

    // The blocks after it move up, so positions keep no gaps. The database
    // removes the block's own row (heading_blocks and so on) with it.
    @Transactional
    public void deleteBlock(UUID lessonId, UUID blockId) {
        ContentBlock block = lookup.findBlock(lessonId, blockId);
        UUID sectionId = block.getSection().getId();

        blockRepository.delete(block);

        int position = 0;
        for (ContentBlock other : blockRepository.findBySectionIdOrderByDisplayOrderAsc(sectionId)) {
            if (!other.getId().equals(blockId)) {
                other.setDisplayOrder(position++);
            }
        }
    }

    // ============================================
    // Helpers
    // ============================================

    private BlockHandler handlerFor(BlockType type) {
        return handlers.get(type);
    }

    private BlockResponse toResponse(ContentBlock block) {
        return handlerFor(block.getType()).toResponse(block);
    }
}
