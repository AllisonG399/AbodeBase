package com.abodebase.api.content.service.image;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Checks the parts of the Cloudinary storage that need no network: it refuses
 * to work without CLOUDINARY_URL, and it reads Cloudinary's answer correctly.
 * The upload itself was checked by hand against the real account on
 * 2026-12-29 (AGENTS.md).
 *
 * Tests Include:
 * Without A URL Nothing Is Sent
 * Reads Cloudinary's Answer
 */
class CloudinaryImageStorageTest {

    // ============================================
    // Without A URL Nothing Is Sent
    // ============================================

    @Test
    void withoutAUrlUploadsAndDeletesAreRefused() {
        CloudinaryImageStorage storage = new CloudinaryImageStorage("", "abodebase/test");

        assertThatThrownBy(() -> storage.store(new byte[] {1}))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Image uploads need CLOUDINARY_URL to be set.");
        assertThatThrownBy(() -> storage.delete("abodebase/test/salt"))
            .isInstanceOf(IllegalStateException.class);
    }

    // ============================================
    // Reads Cloudinary's Answer
    // ============================================

    @Test
    void readsTheStoredCopysDetails() {
        StoredImage stored = CloudinaryImageStorage.toStoredImage(Map.of(
            "public_id", "abodebase/test/salt",
            "secure_url", "https://res.cloudinary.com/demo/image/upload/v1/abodebase/test/salt.jpg",
            "width", 2400,
            "height", 1600,
            // Cloudinary may send a long; it is read as a number either way.
            "bytes", 229_991L,
            "format", "jpg"
        ));

        assertThat(stored).isEqualTo(new StoredImage(
            "abodebase/test/salt",
            "https://res.cloudinary.com/demo/image/upload/v1/abodebase/test/salt.jpg",
            2400,
            1600,
            229_991
        ));
    }
}
