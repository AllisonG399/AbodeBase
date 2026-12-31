package com.abodebase.api.content.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.abodebase.api.content.dto.Area;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * The read-only copy readers see, written when the admin presses
 * "Publish changes" (ADR-0006). Public pages read only this, never the
 * block tables, which hold the drafts.
 *
 * Its key is the document's ID, so a document has one published copy and
 * publishing again replaces it. When the JSON's shape changes, a migration
 * converts the saved copies and bumps formatVersion: never rebuild them from
 * the block tables.
 */
@Entity
@Table(name = "published_content")
public class PublishedContent {

    // ============================================
    // Fields
    // ============================================

    // Not generated: set once from the document it copies.
    @Id
    @Column(name = "document_id", nullable = false, updatable = false)
    private UUID documentId;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "summary", nullable = false, length = 160)
    private String summary;

    // Stored as text; without @JdbcTypeCode, Hibernate expects a MySQL ENUM column.
    // Empty for articles (milestone 8).
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "area", length = 30)
    private Area area;

    // The sections and blocks as one JSON document, built by the service.
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "content", nullable = false)
    private String content;

    // The shape of the JSON in content; starts at 1.
    @Column(name = "format_version", nullable = false)
    private int formatVersion;

    // Set by the service on every publish, so there is no @PrePersist here.
    @Column(name = "published_at", nullable = false)
    private LocalDateTime publishedAt;

    // The published languages and tools (ADR-0016), copied from the draft on
    // publish so public filters use what was published. Same loading as Lesson.topics.
    @BatchSize(size = 20)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "published_topics",
        joinColumns = @JoinColumn(name = "document_id"),
        inverseJoinColumns = @JoinColumn(name = "topic_id")
    )
    private Set<Topic> topics = new HashSet<>();

    // The images the copy shows, recorded on publish, so "is this image still
    // used?" is a query, never a search through the JSON. Same loading as topics.
    @BatchSize(size = 20)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "published_images",
        joinColumns = @JoinColumn(name = "document_id"),
        inverseJoinColumns = @JoinColumn(name = "image_id")
    )
    private Set<Image> images = new HashSet<>();

    // ============================================
    // Constructors
    // ============================================

    // For Hibernate only.
    protected PublishedContent() {
    }

    public PublishedContent(UUID documentId) {
        this.documentId = documentId;
    }

    // ============================================
    // Getters
    // ============================================

    public UUID getDocumentId() {
        return documentId;
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public Area getArea() {
        return area;
    }

    public String getContent() {
        return content;
    }

    public int getFormatVersion() {
        return formatVersion;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public Set<Topic> getTopics() {
        return topics;
    }

    public Set<Image> getImages() {
        return images;
    }

    // ============================================
    // Setters
    // ============================================

    public void setTitle(String title) {
        this.title = title;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public void setArea(Area area) {
        this.area = area;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setFormatVersion(int formatVersion) {
        this.formatVersion = formatVersion;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }
}
