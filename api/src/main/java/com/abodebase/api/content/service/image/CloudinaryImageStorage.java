package com.abodebase.api.content.service.image;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

/**
 * Keeps lesson images in Cloudinary (ADR-0007), with the key from
 * CLOUDINARY_URL, which only the API ever sees.
 *
 * Every upload carries the incoming transformation c_limit,w_2400,h_2400, so
 * Cloudinary stores a processed copy instead of the file sent: that removes
 * photo details such as GPS location (checked 2026-12-29) and caps the size.
 */
@Component
public class CloudinaryImageStorage implements ImageStorage {

    private static final Logger log = LoggerFactory.getLogger(CloudinaryImageStorage.class);

    private static final int MAX_SIDE = 2400;

    // Null when CLOUDINARY_URL is empty, as in tests and CI.
    private final Cloudinary cloudinary;
    private final String folder;

    public CloudinaryImageStorage(
        @Value("${abodebase.cloudinary.url:}") String url,
        @Value("${abodebase.cloudinary.folder:abodebase/local}") String folder
    ) {
        this.cloudinary = url.isBlank() ? null : new Cloudinary(url);
        this.folder = folder;
        if (cloudinary == null) {
            log.warn("CLOUDINARY_URL is empty, so image uploads are switched off");
        }
    }

    @Override
    public StoredImage store(byte[] data) {
        Map<?, ?> result;
        try {
            result = configured().uploader().upload(data, ObjectUtils.asMap(
                "folder", folder,
                "resource_type", "image",
                // A second guard after our own check of the file's first bytes.
                "allowed_formats", "png,jpg,webp",
                "transformation", new Transformation<>().crop("limit").width(MAX_SIDE).height(MAX_SIDE)
            ));
        } catch (IOException exception) {
            throw new UncheckedIOException("Cloudinary refused the upload", exception);
        }
        return toStoredImage(result);
    }

    @Override
    public void delete(String providerId) {
        try {
            configured().uploader().destroy(providerId, ObjectUtils.asMap(
                "resource_type", "image",
                // Also removes the copies Cloudinary's servers keep.
                "invalidate", true
            ));
        } catch (IOException exception) {
            throw new UncheckedIOException("Cloudinary could not delete " + providerId, exception);
        }
    }

    // ============================================
    // Helpers
    // ============================================

    // Cloudinary answers with a plain map; these are the parts we keep.
    static StoredImage toStoredImage(Map<?, ?> result) {
        return new StoredImage(
            (String) result.get("public_id"),
            (String) result.get("secure_url"),
            ((Number) result.get("width")).intValue(),
            ((Number) result.get("height")).intValue(),
            ((Number) result.get("bytes")).intValue()
        );
    }

    private Cloudinary configured() {
        if (cloudinary == null) {
            throw new IllegalStateException("Image uploads need CLOUDINARY_URL to be set.");
        }
        return cloudinary;
    }
}
