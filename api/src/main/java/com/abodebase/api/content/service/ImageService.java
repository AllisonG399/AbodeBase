package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.ImageFormat;
import com.abodebase.api.content.dto.ImageResponse;
import com.abodebase.api.content.entity.Image;
import com.abodebase.api.content.repository.ImageRepository;
import com.abodebase.api.content.service.image.ImageStorage;
import com.abodebase.api.content.service.image.StoredImage;
import com.abodebase.api.content.validation.ImageFormats;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * Uploads a lesson's images (ADR-0007). The file is checked here, by size and
 * by its first bytes, before anything reaches Cloudinary. The new image
 * belongs to the lesson; an image block then points to it by its ID.
 */
@Service
public class ImageService {

    private static final Logger log = LoggerFactory.getLogger(ImageService.class);

    // 4 MB (AGENTS.md), the same as spring.servlet.multipart.max-file-size.
    static final int MAX_BYTES = 4 * 1024 * 1024;

    private final LessonContentLookup lookup;
    private final ImageRepository imageRepository;
    private final ImageStorage storage;
    private final ImageUploadLimiter limiter;

    public ImageService(
        LessonContentLookup lookup,
        ImageRepository imageRepository,
        ImageStorage storage,
        ImageUploadLimiter limiter
    ) {
        this.lookup = lookup;
        this.imageRepository = imageRepository;
        this.storage = storage;
        this.limiter = limiter;
    }

    @Transactional
    public ImageResponse upload(UUID lessonId, byte[] data) {
        UUID documentId = lookup.documentIdOf(lessonId);

        if (data.length == 0) {
            throw new BadRequestException("Choose an image to upload.");
        }
        if (data.length > MAX_BYTES) {
            throw new BadRequestException("Choose an image of 4 MB or less.");
        }
        ImageFormat format = ImageFormats.detect(data)
            .orElseThrow(() -> new BadRequestException("Choose a PNG, JPEG or WebP image."));

        if (!limiter.tryUpload()) {
            log.warn("Image upload limit reached for lesson {}", lessonId);
            throw new ResponseStatusException(
                HttpStatus.TOO_MANY_REQUESTS,
                "That's a lot of uploads for one hour. Please try again later."
            );
        }

        StoredImage stored = storage.store(data);
        Image image;
        try {
            image = imageRepository.saveAndFlush(new Image(
                documentId,
                stored.providerId(),
                stored.url(),
                stored.width(),
                stored.height(),
                stored.bytes(),
                format
            ));
        } catch (RuntimeException exception) {
            // Without its row nothing would ever delete the file, so it goes now.
            deleteQuietly(stored.providerId());
            throw exception;
        }

        log.info("Image {} uploaded to lesson {}", image.getId(), lessonId);
        return new ImageResponse(image.getId(), image.getUrl(), image.getWidth(), image.getHeight());
    }

    // ============================================
    // Helpers
    // ============================================

    private void deleteQuietly(String providerId) {
        try {
            storage.delete(providerId);
        } catch (RuntimeException exception) {
            log.warn("Could not delete the file of an image that failed to save", exception);
        }
    }
}
