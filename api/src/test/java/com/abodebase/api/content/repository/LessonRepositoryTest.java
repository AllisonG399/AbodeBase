package com.abodebase.api.content.repository;

import com.abodebase.api.content.entity.Area;
import com.abodebase.api.content.entity.ContentDocument;
import com.abodebase.api.content.entity.Lesson;
import com.abodebase.api.content.entity.LessonStatus;
import com.abodebase.api.content.entity.Topic;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Checks that lessons, their documents and topics save and load from MySQL.
 *
 * Tests Include:
 * Saves And Reloads A Lesson
 * Lesson Slugs Are Unique
 * Topics Spelled Differently Cannot Both Be Saved
 * Deleting A Lesson Keeps Its Topics
 */
@SpringBootTest
@Transactional
class LessonRepositoryTest {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private ContentDocumentRepository documentRepository;

    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private EntityManager entityManager;

    // ============================================
    // Saves And Reloads A Lesson
    // ============================================

    @Test
    void savesAndReloadsALessonWithItsDocumentAndTopics() {
        ContentDocument document = documentRepository.save(new ContentDocument());

        Topic topic = new Topic();
        topic.setName("Spring Boot");
        topic.setSlug("spring-boot");
        topicRepository.save(topic);

        Lesson lesson = new Lesson();
        lesson.setDocument(document);
        lesson.setTitle("Hashing passwords");
        lesson.setSlug("hashing-passwords");
        lesson.setSummary("Store a hash, never the password itself.");
        lesson.setArea(Area.BACK_END);
        lesson.getTopics().add(topic);
        lessonRepository.save(lesson);

        entityManager.flush();
        entityManager.clear();

        Lesson loaded = lessonRepository.findBySlug("hashing-passwords").orElseThrow();

        assertThat(loaded.getId()).isNotNull();
        assertThat(loaded.getTitle()).isEqualTo("Hashing passwords");
        assertThat(loaded.getSummary()).isEqualTo("Store a hash, never the password itself.");
        assertThat(loaded.getArea()).isEqualTo(Area.BACK_END);
        assertThat(loaded.getStatus()).isEqualTo(LessonStatus.DRAFT);
        assertThat(loaded.getPublishedAt()).isNull();
        assertThat(loaded.getCreatedAt()).isNotNull();
        assertThat(loaded.getDocument().getId()).isEqualTo(document.getId());
        assertThat(loaded.getTopics())
            .extracting(Topic::getName)
            .containsExactly("Spring Boot");
    }

    // ============================================
    // Lesson Slugs Are Unique
    // ============================================

    @Test
    void lessonSlugsAreUnique() {
        lessonRepository.saveAndFlush(newLesson("First lesson", "same-slug"));

        Lesson second = newLesson("Second lesson", "same-slug");

        assertThatThrownBy(() -> lessonRepository.saveAndFlush(second))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    // ============================================
    // Topics Spelled Differently Cannot Both Be Saved
    // ============================================

    @Test
    void topicsSpelledDifferentlyCannotBothBeSaved() {
        // Both spellings make the slug "javascript", which must be unique (ADR-0016).
        topicRepository.saveAndFlush(newTopic("JavaScript", "javascript"));

        Topic lowercase = newTopic("javascript", "javascript");

        assertThatThrownBy(() -> topicRepository.saveAndFlush(lowercase))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    // ============================================
    // Deleting A Lesson Keeps Its Topics
    // ============================================

    @Test
    void deletingALessonKeepsItsTopics() {
        Topic topic = topicRepository.save(newTopic("MySQL", "mysql"));

        Lesson lesson = newLesson("Database migrations", "database-migrations");
        lesson.getTopics().add(topic);
        lessonRepository.saveAndFlush(lesson);

        lessonRepository.delete(lesson);
        entityManager.flush();
        entityManager.clear();

        // The link row in lesson_topics is gone...
        Number links = (Number) entityManager
            .createNativeQuery("SELECT COUNT(*) FROM lesson_topics WHERE topic_id = :topicId")
            .setParameter("topicId", topic.getId())
            .getSingleResult();
        assertThat(links.longValue()).isZero();

        // ...but the topic stays, ready for other lessons.
        assertThat(topicRepository.findBySlug("mysql")).isPresent();
    }

    // ============================================
    // Helpers
    // ============================================

    // A lesson needs its own document, saved first so document_id points at a real row.
    private Lesson newLesson(String title, String slug) {
        Lesson lesson = new Lesson();
        lesson.setDocument(documentRepository.save(new ContentDocument()));
        lesson.setTitle(title);
        lesson.setSlug(slug);
        return lesson;
    }

    private Topic newTopic(String name, String slug) {
        Topic topic = new Topic();
        topic.setName(name);
        topic.setSlug(slug);
        return topic;
    }
}