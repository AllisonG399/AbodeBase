package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.entity.ContentBlock;
import com.abodebase.api.content.entity.ContentSection;
import com.abodebase.api.content.entity.Lesson;
import com.abodebase.api.content.repository.ContentBlockRepository;
import com.abodebase.api.content.repository.ContentSectionRepository;
import com.abodebase.api.content.repository.LessonRepository;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Finds a lesson's sections and blocks for the editor's services. A section or
 * block counts as found only inside the lesson named in the path, so an ID
 * from another lesson gets the same answer as an unknown one.
 *
 * Call these inside a transaction: the lesson's document and a block's
 * section load lazily.
 */
@Component
public class LessonContentLookup {

    private final LessonRepository lessonRepository;
    private final ContentSectionRepository sectionRepository;
    private final ContentBlockRepository blockRepository;

    LessonContentLookup(
        LessonRepository lessonRepository,
        ContentSectionRepository sectionRepository,
        ContentBlockRepository blockRepository
    ) {
        this.lessonRepository = lessonRepository;
        this.sectionRepository = sectionRepository;
        this.blockRepository = blockRepository;
    }

    Lesson findLesson(UUID lessonId) {
        return lessonRepository.findById(lessonId)
            .orElseThrow(() -> new BadRequestException("Lesson not found."));
    }

    UUID documentIdOf(UUID lessonId) {
        return findLesson(lessonId).getDocument().getId();
    }

    ContentSection findSection(UUID lessonId, UUID sectionId) {
        UUID documentId = documentIdOf(lessonId);
        return sectionRepository.findById(sectionId)
            .filter(section -> section.getDocument().getId().equals(documentId))
            .orElseThrow(() -> new BadRequestException("Section not found."));
    }

    ContentBlock findBlock(UUID lessonId, UUID blockId) {
        UUID documentId = documentIdOf(lessonId);
        return blockRepository.findById(blockId)
            .filter(block -> block.getSection().getDocument().getId().equals(documentId))
            .orElseThrow(() -> new BadRequestException("Block not found."));
    }
}
