package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.BlockRequest;
import com.abodebase.api.content.dto.BlockResponse;
import com.abodebase.api.content.dto.BlockLayoutRequest;
import com.abodebase.api.content.dto.BlockType;
import com.abodebase.api.content.dto.LessonContentResponse;
import com.abodebase.api.content.dto.SectionContentResponse;
import com.abodebase.api.content.dto.SectionLayoutRequest;
import com.abodebase.api.content.entity.ContentBlock;
import com.abodebase.api.content.entity.ContentSection;
import com.abodebase.api.content.repository.ContentBlockRepository;
import com.abodebase.api.content.repository.ContentSectionRepository;
import com.abodebase.api.content.service.block.BlockHandler;
import com.abodebase.api.content.service.block.BlockHandlers;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

    private static final String LAYOUT_MISMATCH =
        "The lesson has changed since this page loaded. Reload it and try again.";

    private final LessonContentLookup lookup;
    private final ContentSectionRepository sectionRepository;
    private final ContentBlockRepository blockRepository;
    private final BlockHandlers handlers;
    private final ImageCleanupService imageCleanup;

    public BlockService(
        LessonContentLookup lookup,
        ContentSectionRepository sectionRepository,
        ContentBlockRepository blockRepository,
        BlockHandlers handlers,
        ImageCleanupService imageCleanup
    ) {
        this.lookup = lookup;
        this.sectionRepository = sectionRepository;
        this.blockRepository = blockRepository;
        this.handlers = handlers;
        this.imageCleanup = imageCleanup;
    }

    // ============================================
    // Read
    // ============================================

    @Transactional(readOnly = true)
    public LessonContentResponse getContent(UUID lessonId) {
        return buildContent(lookup.documentIdOf(lessonId));
    }

    // ============================================
    // Write
    // ============================================

    /**
     * Saves where every block sits after a drag, within a section or into
     * another. A moved block keeps its ID. The layout must name every section
     * and every block of the lesson exactly once, so a stale editor (one that
     * missed an added or deleted block) is refused rather than losing blocks.
     */
    @Transactional
    public LessonContentResponse reorderBlocks(UUID lessonId, BlockLayoutRequest request) {
        UUID documentId = lookup.documentIdOf(lessonId);

        Map<UUID, ContentSection> sectionsById = new HashMap<>();
        for (ContentSection section :
            sectionRepository.findByDocumentIdOrderByDisplayOrderAsc(documentId)) {
            sectionsById.put(section.getId(), section);
        }
        Map<UUID, ContentBlock> blocksById = new HashMap<>();
        for (ContentBlock block :
            blockRepository.findBySectionDocumentIdOrderByDisplayOrderAsc(documentId)) {
            blocksById.put(block.getId(), block);
        }

        List<UUID> sentSections = new ArrayList<>();
        List<UUID> sentBlocks = new ArrayList<>();
        for (SectionLayoutRequest section : request.getSections()) {
            sentSections.add(section.getSectionId());
            sentBlocks.addAll(section.getBlockIds());
        }
        if (!sameItemsOnce(sentSections, sectionsById.keySet())
            || !sameItemsOnce(sentBlocks, blocksById.keySet())) {
            throw new BadRequestException(LAYOUT_MISMATCH);
        }

        for (SectionLayoutRequest layout : request.getSections()) {
            ContentSection section = sectionsById.get(layout.getSectionId());
            List<UUID> blockIds = layout.getBlockIds();
            for (int position = 0; position < blockIds.size(); position++) {
                ContentBlock block = blocksById.get(blockIds.get(position));
                block.setSection(section);
                block.setDisplayOrder(position);
            }
        }

        // The query below saves these changes first, so it reads the new layout.
        return buildContent(documentId);
    }

    @Transactional
    public BlockResponse addBlock(UUID lessonId, UUID sectionId, BlockRequest request) {
        ContentSection section = lookup.findSection(lessonId, sectionId);

        long count = blockRepository.countBySectionId(section.getId());
        if (count >= MAX_BLOCKS_PER_SECTION) {
            throw new BadRequestException(
                "A section can have at most " + MAX_BLOCKS_PER_SECTION + " blocks."
            );
        }

        ContentBlock block = handlerFor(request.getType()).create(request, section.getDocument().getId());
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

        BlockHandler handler = handlerFor(block.getType());
        Set<UUID> before = handler.imageIdsUsed(block);
        handler.update(block, request, block.getSection().getDocument().getId());

        // A swapped picture may now be unused.
        Set<UUID> released = new HashSet<>(before);
        released.removeAll(handler.imageIdsUsed(block));
        imageCleanup.release(released);

        return toResponse(block);
    }

    // The blocks after it move up, so positions keep no gaps. The database
    // removes the block's own row (heading_blocks and so on) with it.
    @Transactional
    public void deleteBlock(UUID lessonId, UUID blockId) {
        ContentBlock block = lookup.findBlock(lessonId, blockId);
        UUID sectionId = block.getSection().getId();
        Set<UUID> released = handlerFor(block.getType()).imageIdsUsed(block);

        blockRepository.delete(block);
        imageCleanup.release(released);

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

    // One query for the sections and one for every block, however many
    // sections there are.
    private LessonContentResponse buildContent(UUID documentId) {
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

    // True when the list holds exactly these IDs, each once.
    private static boolean sameItemsOnce(List<UUID> sent, Set<UUID> expected) {
        return sent.size() == expected.size() && new HashSet<>(sent).equals(expected);
    }

    private BlockHandler handlerFor(BlockType type) {
        return handlers.forType(type);
    }

    private BlockResponse toResponse(ContentBlock block) {
        return handlerFor(block.getType()).toResponse(block);
    }
}
