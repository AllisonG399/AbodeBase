package com.abodebase.api.content.repository;

import com.abodebase.api.content.entity.Lesson;
import com.abodebase.api.content.dto.LessonStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface LessonRepository extends JpaRepository<Lesson, UUID> {
    Optional<Lesson> findBySlug(String slug);

    boolean existsBySlug(String slug);

    // Is the web address used by another lesson? Editing a lesson must not count its own slug.
    boolean existsBySlugAndIdNot(String slug, UUID id);

    long countByStatus(LessonStatus status);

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
}
