package com.abodebase.api.content.repository;

import java.util.Optional;
import java.util.UUID;

import com.abodebase.api.content.entity.Image;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<Image, UUID> {

    // Only through its own lesson, so another lesson's image is "not found".
    Optional<Image> findByIdAndDocumentId(UUID id, UUID documentId);
}
