package com.abodebase.api.content.repository;

import com.abodebase.api.content.dto.Area;
import com.abodebase.api.content.entity.Lesson;
import com.abodebase.api.content.dto.LessonStatus;
import com.abodebase.api.content.entity.Topic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LessonRepository extends JpaRepository<Lesson, UUID> {
    Optional<Lesson> findBySlug(String slug);

    boolean existsBySlug(String slug);

    // Is the web address used by another lesson? Editing a lesson must not count its own slug.
    boolean existsBySlugAndIdNot(String slug, UUID id);

    Optional<Lesson> findBySlugAndStatus(String slug, LessonStatus status);

    long countByStatus(LessonStatus status);

    // Lessons with a status, optionally in one area and with one topic.
    // A null area or topic means "any".
    @Query("""
        SELECT l
        FROM Lesson l
        WHERE l.status = :status
        AND (:area IS NULL OR l.area = :area)
        AND (:topicSlug IS NULL OR EXISTS (
            SELECT 1
            FROM Lesson tagged
            JOIN tagged.topics t
            WHERE tagged = l
            AND t.slug = :topicSlug
        ))
    """)
    Page<Lesson> findByFilters(
        @Param("status") LessonStatus status,
        @Param("area") Area area,
        @Param("topicSlug") String topicSlug,
        Pageable pageable
    );

    // The admin's list: any status when status is null, any title when pattern is null.
    @Query("""
        SELECT l
        FROM Lesson l
        WHERE (:status IS NULL OR l.status = :status)
        AND (:pattern IS NULL OR LOWER(l.title) LIKE :pattern ESCAPE '!')
    """)
    Page<Lesson> findForAdmin(
        @Param("status") LessonStatus status,
        @Param("pattern") String pattern,
        Pageable pageable
    );

    @Query("""
        SELECT DISTINCT l.area
        FROM Lesson l
        WHERE l.status = :status
        AND l.area IS NOT NULL
    """)
    List<Area> findAreasInUse(@Param("status") LessonStatus status);

    @Query("""
        SELECT DISTINCT t
        FROM Lesson l
        JOIN l.topics t
        WHERE l.status = :status
    """)
    List<Topic> findTopicsInUse(@Param("status") LessonStatus status);
}
