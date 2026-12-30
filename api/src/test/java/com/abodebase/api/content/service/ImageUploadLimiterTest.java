package com.abodebase.api.content.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks that uploads stop after 30 in an hour, and that a reset starts the
 * count again.
 *
 * Tests Include:
 * Stops After The Hour's Uploads
 */
class ImageUploadLimiterTest {

    // ============================================
    // Stops After The Hour's Uploads
    // ============================================

    @Test
    void allows30UploadsThenRefusesUntilReset() {
        ImageUploadLimiter limiter = new ImageUploadLimiter();

        for (int i = 0; i < ImageUploadLimiter.MAX_UPLOADS; i++) {
            assertThat(limiter.tryUpload()).isTrue();
        }
        assertThat(limiter.tryUpload()).isFalse();

        limiter.reset();
        assertThat(limiter.tryUpload()).isTrue();
    }
}
