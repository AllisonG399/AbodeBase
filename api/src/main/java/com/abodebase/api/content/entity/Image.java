package com.abodebase.api.content.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

import com.abodebase.api.content.dto.ImageFormat;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * One file uploaded to Cloudinary (ADR-0007), belonging to one lesson's
 * document. Never changed once saved: a new picture is a new image.
 *
 * It is deleted, here and in Cloudinary, only when neither the draft nor
 * the published copy uses it. The database never deletes it with its
 * document, because that would leave the file behind in Cloudinary.
 */
@Entity
@Table(name = "images")
// A lesson's image blocks load their images 20 at a time, not one by one.
@BatchSize(size = 20)
public class Image {

    // ============================================
    // Fields
    // ============================================

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // By ID, so an image never loads its document.
    @Column(name = "document_id", nullable = false, updatable = false)
    private UUID documentId;

    // The storage service's own name for the file, needed to delete it.
    @Column(name = "provider_id", nullable = false, updatable = false)
    private String providerId;

    @Column(name = "url", nullable = false, updatable = false, length = 500)
    private String url;

    @Column(name = "width", nullable = false, updatable = false)
    private int width;

    @Column(name = "height", nullable = false, updatable = false)
    private int height;

    @Column(name = "bytes", nullable = false, updatable = false)
    private int bytes;

    // Stored as text; without @JdbcTypeCode, Hibernate expects a MySQL ENUM column.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "format", nullable = false, updatable = false, length = 10)
    private ImageFormat format;

    // Lets the nightly clean-up find uploads that never reached a block.
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // ============================================
    // Constructors
    // ============================================

    // For Hibernate only.
    protected Image() {
    }

    public Image(
        UUID documentId,
        String providerId,
        String url,
        int width,
        int height,
        int bytes,
        ImageFormat format
    ) {
        this.documentId = documentId;
        this.providerId = providerId;
        this.url = url;
        this.width = width;
        this.height = height;
        this.bytes = bytes;
        this.format = format;
    }

    // ============================================
    // Lifecycle Methods
    // ============================================

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // ============================================
    // Getters
    // ============================================

    public UUID getId() {
        return id;
    }

    public UUID getDocumentId() {
        return documentId;
    }

    public String getProviderId() {
        return providerId;
    }

    public String getUrl() {
        return url;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getBytes() {
        return bytes;
    }

    public ImageFormat getFormat() {
        return format;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
