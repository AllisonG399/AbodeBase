package com.abodebase.api.content.service;

import com.abodebase.api.common.exception.BadRequestException;
import com.abodebase.api.content.dto.ImageFormat;
import com.abodebase.api.content.dto.ImageResponse;
import com.abodebase.api.content.dto.LessonRequest;
import com.abodebase.api.content.entity.Image;
import com.abodebase.api.content.repository.ImageRepository;
import com.abodebase.api.content.repository.LessonRepository;
import com.abodebase.api.content.service.image.ImageStorage;
import com.abodebase.api.content.service.image.StoredImage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Checks the upload rules: what reaches the storage service, what is saved,
 * and what is refused before anything is sent. The storage is a mock, so no
 * test ever uploads to Cloudinary.
 *
 * Tests Include:
 * Upload
 * Refused Files
 * Upload Limit
 * A Failed Save Leaves No File Behind
 */
@SpringBootTest
@Transactional
class ImageServiceTest {

    // The first bytes of a PNG, then filler.
    private static final byte[] PNG = withFiller(0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n');

    @MockitoBean
    private ImageStorage storage;

    @MockitoSpyBean
    private ImageRepository imageRepository;

    @Autowired
    private ImageService imageService;

    @Autowired
    private ImageUploadLimiter limiter;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private LessonRepository lessonRepository;

    @BeforeEach
    void resetTheUploadLimit() {
        limiter.reset();
    }

    // ============================================
    // Upload
    // ============================================

    @Test
    void storesTheFileAndSavesTheImageToTheLesson() {
        UUID lessonId = lesson("stores");
        when(storage.store(PNG)).thenReturn(stored("abodebase/test/stores"));

        ImageResponse response = imageService.upload(lessonId, PNG);

        assertThat(response.getUrl()).isEqualTo("https://res.cloudinary.com/demo/image/upload/abodebase/test/stores.png");
        assertThat(response.getWidth()).isEqualTo(2400);
        assertThat(response.getHeight()).isEqualTo(1600);

        Image saved = imageRepository.findById(response.getId()).orElseThrow();
        assertThat(saved.getDocumentId()).isEqualTo(documentIdOf(lessonId));
        assertThat(saved.getProviderId()).isEqualTo("abodebase/test/stores");
        assertThat(saved.getFormat()).isEqualTo(ImageFormat.PNG);
        // The stored copy's size, not the file sent.
        assertThat(saved.getBytes()).isEqualTo(54_321);
    }

    // ============================================
    // Refused Files
    // ============================================

    @Test
    void refusesAFileThatIsNotAnImage() {
        UUID lessonId = lesson("not-image");

        assertRefused(lessonId, "<svg><script/></svg>".getBytes(), "Choose a PNG, JPEG or WebP image.");
    }

    @Test
    void refusesAnEmptyFile() {
        UUID lessonId = lesson("empty-file");

        assertRefused(lessonId, new byte[0], "Choose an image to upload.");
    }

    @Test
    void refusesAFileOver4Megabytes() {
        UUID lessonId = lesson("too-large");
        byte[] large = Arrays.copyOf(PNG, ImageService.MAX_BYTES + 1);

        assertRefused(lessonId, large, "Choose an image of 4 MB or less.");
    }

    @Test
    void acceptsAFileOfExactly4Megabytes() {
        UUID lessonId = lesson("exactly-4mb");
        byte[] largest = Arrays.copyOf(PNG, ImageService.MAX_BYTES);
        when(storage.store(largest)).thenReturn(stored("abodebase/test/largest"));

        assertThat(imageService.upload(lessonId, largest).getId()).isNotNull();
    }

    @Test
    void refusesAnUnknownLesson() {
        assertThatThrownBy(() -> imageService.upload(UUID.randomUUID(), PNG))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("Lesson not found.");
        verify(storage, never()).store(any());
    }

    // ============================================
    // Upload Limit
    // ============================================

    @Test
    void refusesUploadsPastTheHoursLimit() {
        UUID lessonId = lesson("limit");
        when(storage.store(PNG)).thenAnswer(call -> stored("abodebase/test/" + UUID.randomUUID()));

        for (int i = 0; i < ImageUploadLimiter.MAX_UPLOADS; i++) {
            imageService.upload(lessonId, PNG);
        }

        assertThatThrownBy(() -> imageService.upload(lessonId, PNG))
            .isInstanceOfSatisfying(ResponseStatusException.class, exception -> {
                assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
                assertThat(exception.getReason())
                    .isEqualTo("That's a lot of uploads for one hour. Please try again later.");
            });
    }

    // A refused file doesn't use up the hour's uploads.
    @Test
    void refusedFilesDoNotCountTowardsTheLimit() {
        UUID lessonId = lesson("limit-refused");
        for (int i = 0; i < ImageUploadLimiter.MAX_UPLOADS + 5; i++) {
            assertThatThrownBy(() -> imageService.upload(lessonId, "not an image".getBytes()))
                .isInstanceOf(BadRequestException.class);
        }
        when(storage.store(PNG)).thenReturn(stored("abodebase/test/after-refused"));

        assertThat(imageService.upload(lessonId, PNG).getId()).isNotNull();
    }

    // ============================================
    // A Failed Save Leaves No File Behind
    // ============================================

    @Test
    void deletesTheStoredFileWhenTheImageCannotBeSaved() {
        UUID lessonId = lesson("save-fails");
        when(storage.store(PNG)).thenReturn(stored("abodebase/test/orphan"));
        doThrow(new IllegalStateException("database gone")).when(imageRepository).saveAndFlush(any());

        assertThatThrownBy(() -> imageService.upload(lessonId, PNG))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("database gone");
        verify(storage).delete("abodebase/test/orphan");
    }

    // ============================================
    // Helpers
    // ============================================

    private UUID lesson(String slug) {
        LessonRequest request = new LessonRequest();
        request.setTitle("Images test");
        request.setSlug("image-test-" + slug);
        return lessonService.createLesson(request).getId();
    }

    private UUID documentIdOf(UUID lessonId) {
        return lessonRepository.findById(lessonId).orElseThrow().getDocument().getId();
    }

    private static StoredImage stored(String providerId) {
        return new StoredImage(
            providerId,
            "https://res.cloudinary.com/demo/image/upload/" + providerId + ".png",
            2400,
            1600,
            54_321
        );
    }

    private void assertRefused(UUID lessonId, byte[] data, String message) {
        assertThatThrownBy(() -> imageService.upload(lessonId, data))
            .isInstanceOf(BadRequestException.class)
            .hasMessage(message);
        verify(storage, never()).store(any());
    }

    private static byte[] withFiller(int... first) {
        byte[] data = new byte[64];
        for (int i = 0; i < first.length; i++) {
            data[i] = (byte) first[i];
        }
        return data;
    }
}
