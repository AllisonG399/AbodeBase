package com.abodebase.api.content.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.abodebase.api.content.entity.Image;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ImageRepository extends JpaRepository<Image, UUID> {

    // Only through its own lesson, so another lesson's image is "not found".
    Optional<Image> findByIdAndDocumentId(UUID id, UUID documentId);

    // "Unused": no block in any draft shows it, and no published copy does.
    String UNUSED = """
        NOT EXISTS (SELECT b.id FROM ImageBlock b WHERE b.image = i)
        AND NOT EXISTS (SELECT p.documentId FROM PublishedContent p JOIN p.images shown WHERE shown = i)
        """;

    // Of these images, the ones nothing uses any more.
    @Query("SELECT i FROM Image i WHERE i.id IN :ids AND " + UNUSED)
    List<Image> findUnusedAmong(@Param("ids") Collection<UUID> ids);

    // For the nightly clean-up: unused images older than the given time.
    @Query("SELECT i FROM Image i WHERE i.createdAt < :before AND " + UNUSED)
    List<Image> findUnusedCreatedBefore(@Param("before") LocalDateTime before);
}
