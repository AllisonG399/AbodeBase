package com.abodebase.api.content.repository;

import com.abodebase.api.content.entity.ContentBlock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContentBlockRepository extends JpaRepository<ContentBlock, UUID> {
    List<ContentBlock> findBySectionIdOrderByDisplayOrderAsc(UUID sectionId);
}
