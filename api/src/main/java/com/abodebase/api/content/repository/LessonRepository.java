package com.abodebase.api.content.repository;

import com.abodebase.api.content.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LessonRepository extends JpaRepository<Lesson, UUID> {
    Optional<Lesson> findBySlug(String slug);

    boolean existsBySlug(String slug);

    // Is the web address used by another lesson? Editing a lesson must not count its own slug.
    boolean existsBySlugAndIdNot(String slug, UUID id);
}
