package com.abodebase.api.content.repository;

import com.abodebase.api.content.entity.PublishedContent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PublishedContentRepository extends JpaRepository<PublishedContent, UUID> {
}
