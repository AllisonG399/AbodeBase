package com.abodebase.api.content.repository;

import com.abodebase.api.content.dto.Area;
import com.abodebase.api.content.dto.ImageFormat;
import com.abodebase.api.content.entity.ContentDocument;
import com.abodebase.api.content.entity.Image;
import com.abodebase.api.content.entity.PublishedContent;

import jakarta.persistence.EntityManager;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Checks that an image saves with its details, is found only through its own
 * lesson, and is never deleted by the database: not with its document, and
 * not with the published copy that shows it.
 *
 * Tests Include:
 * Saves And Reloads An Image
 * Found Only Through Its Own Document
 * A Storage Name Is Used Once
 * A Document With Images Can't Be Deleted By The Database
 * Deleting A Published Copy Keeps Its Images
 */
@SpringBootTest
@Transactional
class ImageRepositoryTest {

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private ContentDocumentRepository documentRepository;

    @Autowired
    private PublishedContentRepository publishedRepository;

    @Autowired
    private EntityManager entityManager;

    // ============================================
    // Saves And Reloads An Image
    // ============================================

    @Test
    void savesAndReloadsAnImageWithItsDetails() {
        ContentDocument document = documentRepository.save(new ContentDocument());
        Image image = imageRepository.save(newImage(document.getId(), "lessons/salt"));

        entityManager.flush();
        entityManager.clear();

        Image loaded = imageRepository.findById(image.getId()).orElseThrow();

        assertThat(loaded.getDocumentId()).isEqualTo(document.getId());
        assertThat(loaded.getProviderId()).isEqualTo("lessons/salt");
        assertThat(loaded.getUrl()).isEqualTo("https://res.cloudinary.com/demo/image/upload/lessons/salt.webp");
        assertThat(loaded.getWidth()).isEqualTo(1600);
        assertThat(loaded.getHeight()).isEqualTo(900);
        assertThat(loaded.getBytes()).isEqualTo(245_000);
        assertThat(loaded.getFormat()).isEqualTo(ImageFormat.WEBP);
        assertThat(loaded.getCreatedAt()).isNotNull();
        // Stored by name, as the CHECK in V6__ expects.
        assertThat(entityManager
            .createNativeQuery("SELECT format FROM images WHERE id = :id")
            .setParameter("id", image.getId())
            .getSingleResult()).isEqualTo("WEBP");
    }

    // ============================================
    // Found Only Through Its Own Document
    // ============================================

    @Test
    void findsAnImageOnlyThroughItsOwnDocument() {
        ContentDocument own = documentRepository.save(new ContentDocument());
        ContentDocument other = documentRepository.save(new ContentDocument());
        Image image = imageRepository.save(newImage(own.getId(), "lessons/own"));

        assertThat(imageRepository.findByIdAndDocumentId(image.getId(), own.getId())).isPresent();
        assertThat(imageRepository.findByIdAndDocumentId(image.getId(), other.getId())).isEmpty();
    }

    // ============================================
    // A Storage Name Is Used Once
    // ============================================

    @Test
    void refusesASecondImageWithTheSameStorageName() {
        ContentDocument document = documentRepository.save(new ContentDocument());
        imageRepository.saveAndFlush(newImage(document.getId(), "lessons/twice"));

        assertThatThrownBy(() -> imageRepository.saveAndFlush(newImage(document.getId(), "lessons/twice")))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    // ============================================
    // A Document With Images Can't Be Deleted By The Database
    // ============================================

    @Test
    void refusesToDeleteADocumentThatStillHasImages() {
        ContentDocument document = documentRepository.save(new ContentDocument());
        imageRepository.save(newImage(document.getId(), "lessons/kept"));

        entityManager.flush();
        entityManager.clear();

        // No cascade: the rows can't go while their files are still in Cloudinary.
        assertThatThrownBy(() -> {
            documentRepository.deleteById(document.getId());
            entityManager.flush();
        }).isInstanceOf(ConstraintViolationException.class);
    }

    // ============================================
    // Deleting A Published Copy Keeps Its Images
    // ============================================

    @Test
    void deletingAPublishedCopyRemovesItsImageLinksButKeepsTheImages() {
        ContentDocument document = documentRepository.save(new ContentDocument());
        Image image = imageRepository.save(newImage(document.getId(), "lessons/shown"));

        PublishedContent published = new PublishedContent(document.getId());
        published.setTitle("Hashing passwords");
        published.setSummary("Store a hash, never the password itself.");
        published.setArea(Area.SECURITY);
        published.setContent("{\"sections\":[]}");
        published.setFormatVersion(1);
        published.setPublishedAt(LocalDateTime.now());
        published.getImages().add(image);
        publishedRepository.save(published);

        entityManager.flush();
        entityManager.clear();

        assertThat(publishedRepository.findById(document.getId()).orElseThrow().getImages())
            .extracting(Image::getProviderId)
            .containsExactly("lessons/shown");

        publishedRepository.deleteById(document.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(countPublishedImages(document.getId())).isZero();
        // The API decides when an image is no longer used, never the database.
        assertThat(imageRepository.findById(image.getId())).isPresent();
    }

    // ============================================
    // Helpers
    // ============================================

    private Image newImage(UUID documentId, String providerId) {
        return new Image(
            documentId,
            providerId,
            "https://res.cloudinary.com/demo/image/upload/" + providerId + ".webp",
            1600,
            900,
            245_000,
            ImageFormat.WEBP
        );
    }

    private long countPublishedImages(UUID documentId) {
        Number count = (Number) entityManager
            .createNativeQuery("SELECT COUNT(*) FROM published_images WHERE document_id = :documentId")
            .setParameter("documentId", documentId)
            .getSingleResult();
        return count.longValue();
    }
}
