package com.abodebase.api.content.repository;

import com.abodebase.api.content.entity.ContentSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContentSectionRepository extends JpaRepository<ContentSection, UUID> {
    List<ContentSection> findByDocumentIdOrderByDisplayOrderAsc(UUID documentId);

    long countByDocumentId(UUID documentId);
}
