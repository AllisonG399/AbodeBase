package com.abodebase.api.content.repository;

import com.abodebase.api.content.entity.ContentDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ContentDocumentRepository extends JpaRepository<ContentDocument, UUID> {
}
