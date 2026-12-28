package com.abodebase.api.content.repository;

import com.abodebase.api.content.dto.Area;
import com.abodebase.api.content.dto.LessonStatus;
import com.abodebase.api.content.entity.PublishedContent;
import com.abodebase.api.content.entity.Topic;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The published copies (ADR-0006). Public pages read only these, joined to
 * their lesson by document for the slug and status; never the lesson's own
 * title, summary, area or topics, which hold the draft.
 *
 * The status check is belt and braces: taking a lesson off the site already
 * deletes its copy.
 */
public interface PublishedContentRepository extends JpaRepository<PublishedContent, UUID> {

    // The filters shared by both list orders. A null area or topic means "any".
    String PUBLISHED_LESSONS = """
        FROM PublishedContent p
        JOIN Lesson l ON l.document.id = p.documentId
        WHERE l.status = :status
        AND (:area IS NULL OR p.area = :area)
        AND (:topicSlug IS NULL OR EXISTS (
            SELECT 1
            FROM PublishedContent tagged
            JOIN tagged.topics t
            WHERE tagged = p
            AND t.slug = :topicSlug
        ))
        """;

    String ROW = "SELECT new com.abodebase.api.content.repository.PublishedLessonRow(l.slug, l.publishedAt, p) ";

    // Newest first by first publish, so republishing doesn't move a lesson up.
    // Ties are broken by title, so the order never changes between requests.
    @Query(
        value = ROW + PUBLISHED_LESSONS + "ORDER BY l.publishedAt DESC, p.title ASC",
        countQuery = "SELECT COUNT(p) " + PUBLISHED_LESSONS
    )
    Page<PublishedLessonRow> findNewest(
        @Param("status") LessonStatus status,
        @Param("area") Area area,
        @Param("topicSlug") String topicSlug,
        Pageable pageable
    );

    @Query(
        value = ROW + PUBLISHED_LESSONS + "ORDER BY p.title ASC",
        countQuery = "SELECT COUNT(p) " + PUBLISHED_LESSONS
    )
    Page<PublishedLessonRow> findByTitle(
        @Param("status") LessonStatus status,
        @Param("area") Area area,
        @Param("topicSlug") String topicSlug,
        Pageable pageable
    );

    @Query(ROW + """
        FROM PublishedContent p
        JOIN Lesson l ON l.document.id = p.documentId
        WHERE l.status = :status
        AND l.slug = :slug
        """)
    Optional<PublishedLessonRow> findBySlug(
        @Param("slug") String slug,
        @Param("status") LessonStatus status
    );

    @Query("""
        SELECT DISTINCT p.area
        FROM PublishedContent p
        JOIN Lesson l ON l.document.id = p.documentId
        WHERE l.status = :status
        AND p.area IS NOT NULL
        """)
    List<Area> findAreasInUse(@Param("status") LessonStatus status);

    @Query("""
        SELECT DISTINCT t
        FROM PublishedContent p
        JOIN Lesson l ON l.document.id = p.documentId
        JOIN p.topics t
        WHERE l.status = :status
        """)
    List<Topic> findTopicsInUse(@Param("status") LessonStatus status);
}
