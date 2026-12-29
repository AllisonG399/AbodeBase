package com.abodebase.api.content.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

import com.abodebase.api.content.dto.BlockType;

/**
 * The shared part of every block, stored in content_blocks (ADR-0004).
 * Each block type is a subclass with its own table, joined on the same ID,
 * so adding a type means adding a class, never changing this one.
 * Hibernate writes the subclass's type name into block_type and reads it
 * back to know which class to create.
 */
@Entity
@Table(name = "content_blocks")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "block_type", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class ContentBlock {

    // ============================================
    // Fields
    // ============================================

    // Never changes, because learners' flashcards will point to it (ADR-0006).
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private ContentSection section;

    // Position in the section; a reorder rewrites every block's value.
    @Column(name = "display_order", nullable = false)
    private int displayOrder;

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
    // Getters
    // ============================================

    // Each block type returns its own value; Hibernate stores the same name in block_type.
    public abstract BlockType getType();

    public UUID getId() {
        return id;
    }

    public ContentSection getSection() {
        return section;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // ============================================
    // Setters
    // ============================================

    public void setSection(ContentSection section) {
        this.section = section;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }
}
