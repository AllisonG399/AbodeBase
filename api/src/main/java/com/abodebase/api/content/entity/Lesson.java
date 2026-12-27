package com.abodebase.api.content.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.abodebase.api.content.dto.Area;
import com.abodebase.api.content.dto.LessonStatus;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "lessons")
public class Lesson {

    // ============================================
    // Fields
    // ============================================

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Each lesson owns one document; its sections and blocks arrive in milestone 5 (ADR-0004).
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id", nullable = false, unique = true)
    private ContentDocument document;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "slug", nullable = false, length = 80)
    private String slug;

    // Empty while a draft; required before publishing.
    @Column(name = "summary", length = 160)
    private String summary;

    // Stored as text; without @JdbcTypeCode, Hibernate expects a MySQL ENUM column.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "area", length = 30)
    private Area area;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private LessonStatus status = LessonStatus.DRAFT;

    // When the lesson was first published; the public list sorts by it.
    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    // Languages and tools from the shared list (ADR-0016). LAZY, so a list of
    // lessons does not load every lesson's topics unless it needs them. BatchSize
    // loads the topics of up to 20 lessons in one query instead of one each (N+1).
    @BatchSize(size = 20)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "lesson_topics",
        joinColumns = @JoinColumn(name = "lesson_id"),
        inverseJoinColumns = @JoinColumn(name = "topic_id")
    )
    private Set<Topic> topics = new HashSet<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ============================================
    // Lifecycle Methods
    // ============================================

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ============================================
    // Getters and Setters
    // ============================================

    // Id
    public UUID getId() {
        return id;
    }

    // Document
    public ContentDocument getDocument() {
        return document;
    }

    public void setDocument(ContentDocument document) {
        this.document = document;
    }

    // Title
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    // Slug
    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    // Summary
    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    // Area
    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }

    // Status
    public LessonStatus getStatus() {
        return status;
    }

    public void setStatus(LessonStatus status) {
        this.status = status;
    }

    // Published At
    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    // Topics
    public Set<Topic> getTopics() {
        return topics;
    }

    public void setTopics(Set<Topic> topics) {
        this.topics = topics;
    }

    // Timestamps
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
