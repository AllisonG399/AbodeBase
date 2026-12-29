package com.abodebase.api.content.repository;

import com.abodebase.api.content.dto.Area;
import com.abodebase.api.content.entity.ContentDocument;
import com.abodebase.api.content.entity.PublishedContent;
import com.abodebase.api.content.entity.Topic;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks that a published copy saves with its JSON and topics, that
 * publishing again replaces it, and that it goes with its document.
 *
 * Tests Include:
 * Saves And Reloads A Published Copy
 * Publishing Again Replaces The Copy
 * Deleting A Document Deletes Its Published Copy
 */
@SpringBootTest
@Transactional
class PublishedContentRepositoryTest {

    private static final String CONTENT = "{\"sections\":[{\"title\":\"Hash before you save\",\"blocks\":[]}]}";

    @Autowired
    private PublishedContentRepository publishedRepository;

    @Autowired
    private ContentDocumentRepository documentRepository;

    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private EntityManager entityManager;

    // ============================================
    // Saves And Reloads A Published Copy
    // ============================================

    @Test
    void savesAndReloadsAPublishedCopyWithItsJsonAndTopics() {
        ContentDocument document = documentRepository.save(new ContentDocument());
        Topic topic = saveTopic("Spring Security", "spring-security");

        PublishedContent published = newCopy(document.getId(), "Hashing passwords");
        published.getTopics().add(topic);
        publishedRepository.save(published);

        entityManager.flush();
        entityManager.clear();

        PublishedContent loaded = publishedRepository.findById(document.getId()).orElseThrow();

        assertThat(loaded.getTitle()).isEqualTo("Hashing passwords");
        assertThat(loaded.getSummary()).isEqualTo("Store a hash, never the password itself.");
        assertThat(loaded.getArea()).isEqualTo(Area.SECURITY);
        assertThat(loaded.getFormatVersion()).isEqualTo(1);
        assertThat(loaded.getPublishedAt()).isNotNull();
        // MySQL stores JSON in its own form (spaces after : and ,), so compare without spaces.
        assertThat(withoutSpaces(loaded.getContent())).isEqualTo(withoutSpaces(CONTENT));
        assertThat(loaded.getTopics())
            .extracting(Topic::getName)
            .containsExactly("Spring Security");
    }

    // ============================================
    // Publishing Again Replaces The Copy
    // ============================================

    @Test
    void publishingAgainReplacesTheCopyInsteadOfAddingOne() {
        ContentDocument document = documentRepository.save(new ContentDocument());
        publishedRepository.save(newCopy(document.getId(), "First title"));

        entityManager.flush();
        entityManager.clear();

        // The same document ID, so this updates the existing row.
        publishedRepository.save(newCopy(document.getId(), "Second title"));

        entityManager.flush();
        entityManager.clear();

        assertThat(publishedRepository.findById(document.getId()).orElseThrow().getTitle())
            .isEqualTo("Second title");
        assertThat(countRows("published_content", document.getId())).isEqualTo(1);
    }

    // ============================================
    // Deleting A Document Deletes Its Published Copy
    // ============================================

    @Test
    void deletingADocumentDeletesItsPublishedCopyAndTopics() {
        ContentDocument document = documentRepository.save(new ContentDocument());
        Topic topic = saveTopic("Java", "java");

        PublishedContent published = newCopy(document.getId(), "Goes with the document");
        published.getTopics().add(topic);
        publishedRepository.save(published);

        entityManager.flush();
        entityManager.clear();

        // The database's ON DELETE CASCADE removes the copy, and from it the topic links.
        documentRepository.deleteById(document.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(publishedRepository.findById(document.getId())).isEmpty();
        assertThat(countRows("published_topics", document.getId())).isZero();
        // The topic itself stays: other lessons may use it.
        assertThat(topicRepository.findBySlug("java")).isPresent();
    }

    // ============================================
    // Helpers
    // ============================================

    private PublishedContent newCopy(UUID documentId, String title) {
        PublishedContent published = new PublishedContent(documentId);
        published.setTitle(title);
        published.setSummary("Store a hash, never the password itself.");
        published.setArea(Area.SECURITY);
        published.setContent(CONTENT);
        published.setFormatVersion(1);
        published.setPublishedAt(LocalDateTime.now());
        return published;
    }

    private Topic saveTopic(String name, String slug) {
        Topic topic = new Topic();
        topic.setName(name);
        topic.setSlug(slug);
        return topicRepository.save(topic);
    }

    // The table names are fixed in this file, never typed by a user.
    private long countRows(String table, UUID documentId) {
        Number count = (Number) entityManager
            .createNativeQuery("SELECT COUNT(*) FROM " + table + " WHERE document_id = :documentId")
            .setParameter("documentId", documentId)
            .getSingleResult();
        return count.longValue();
    }

    private String withoutSpaces(String json) {
        return json.replace(" ", "");
    }
}
