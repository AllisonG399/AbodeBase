package com.abodebase.api.content.repository;

import com.abodebase.api.content.entity.ContentDocument;
import com.abodebase.api.content.entity.ContentSection;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks that a document's sections save, load in lesson order and are
 * deleted with their document.
 *
 * Tests Include:
 * Sections Load In Lesson Order
 * Only The Document's Own Sections
 * Deleting A Document Deletes Its Sections
 */
@SpringBootTest
@Transactional
class ContentSectionRepositoryTest {

    @Autowired
    private ContentSectionRepository sectionRepository;

    @Autowired
    private ContentDocumentRepository documentRepository;

    @Autowired
    private EntityManager entityManager;

    // ============================================
    // Sections Load In Lesson Order
    // ============================================

    @Test
    void sectionsLoadInLessonOrderWhateverOrderTheyWereSavedIn() {
        ContentDocument document = documentRepository.save(new ContentDocument());

        // Saved out of order, so the order must come from the query.
        saveSection(document, "Third", 2);
        saveSection(document, "First", 0);
        saveSection(document, "Second", 1);

        entityManager.flush();
        entityManager.clear();

        List<ContentSection> sections =
            sectionRepository.findByDocumentIdOrderByDisplayOrderAsc(document.getId());

        assertThat(sections)
            .extracting(ContentSection::getTitle)
            .containsExactly("First", "Second", "Third");
        assertThat(sections.get(0).getId()).isNotNull();
        assertThat(sections.get(0).getCreatedAt()).isNotNull();
    }

    // ============================================
    // Only The Document's Own Sections
    // ============================================

    @Test
    void findsOnlyTheSectionsOfTheDocumentAskedFor() {
        ContentDocument document = documentRepository.save(new ContentDocument());
        ContentDocument otherDocument = documentRepository.save(new ContentDocument());

        saveSection(document, "Mine", 0);
        saveSection(otherDocument, "Not mine", 0);

        entityManager.flush();
        entityManager.clear();

        assertThat(sectionRepository.findByDocumentIdOrderByDisplayOrderAsc(document.getId()))
            .extracting(ContentSection::getTitle)
            .containsExactly("Mine");
    }

    // ============================================
    // Deleting A Document Deletes Its Sections
    // ============================================

    @Test
    void deletingADocumentDeletesItsSections() {
        ContentDocument document = documentRepository.save(new ContentDocument());
        saveSection(document, "Goes with the document", 0);

        entityManager.flush();
        entityManager.clear();

        // The database's ON DELETE CASCADE removes the sections (ADR-0004).
        documentRepository.deleteById(document.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(sectionRepository.findByDocumentIdOrderByDisplayOrderAsc(document.getId()))
            .isEmpty();
    }

    // ============================================
    // Helpers
    // ============================================

    private void saveSection(ContentDocument document, String title, int displayOrder) {
        ContentSection section = new ContentSection();
        section.setDocument(document);
        section.setTitle(title);
        section.setDisplayOrder(displayOrder);
        sectionRepository.save(section);
    }
}
