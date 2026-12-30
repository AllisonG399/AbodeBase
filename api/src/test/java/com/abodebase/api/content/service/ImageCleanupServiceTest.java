package com.abodebase.api.content.service;

import com.abodebase.api.content.dto.Area;
import com.abodebase.api.content.dto.ImageBlockRequest;
import com.abodebase.api.content.dto.ImageFormat;
import com.abodebase.api.content.dto.LessonRequest;
import com.abodebase.api.content.dto.LessonStatus;
import com.abodebase.api.content.dto.SectionRequest;
import com.abodebase.api.content.entity.Image;
import com.abodebase.api.content.repository.ImageRepository;
import com.abodebase.api.content.repository.LessonRepository;
import com.abodebase.api.content.service.image.ImageStorage;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Checks that an image is deleted, from storage and the database, exactly
 * when neither a draft block nor a published copy uses it any more, and never
 * before (AGENTS.md).
 *
 * Not rolled back like the other tests: the clean-up runs only once a change
 * is saved, so each step here is saved for real, in the throwaway test
 * database. The storage is a mock, so nothing reaches Cloudinary.
 *
 * Tests Include:
 * Draft Changes
 * Published Lessons
 * Uploads Not Yet In A Block
 * Nightly Clean-Up
 */
@SpringBootTest
class ImageCleanupServiceTest {

    @MockitoBean
    private ImageStorage storage;

    @Autowired
    private ImageCleanupService imageCleanup;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private SectionService sectionService;

    @Autowired
    private BlockService blockService;

    @Autowired
    private PublishService publishService;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private TransactionTemplate transaction;

    @BeforeEach
    void forgetEarlierCalls() {
        Mockito.reset(storage);
    }

    // ============================================
    // Draft Changes
    // ============================================

    @Test
    void swappingAnImageInADraftDeletesTheOldOne() {
        UUID lessonId = lesson();
        UUID sectionId = section(lessonId);
        Image first = saveImage(lessonId);
        Image second = saveImage(lessonId);
        UUID blockId = imageBlock(lessonId, sectionId, first);

        blockService.editBlock(lessonId, blockId, imageRequest(second));

        assertDeleted(first);
        assertKept(second);
    }

    @Test
    void editingWithoutASwapDeletesNothing() {
        UUID lessonId = lesson();
        UUID sectionId = section(lessonId);
        Image image = saveImage(lessonId);
        UUID blockId = imageBlock(lessonId, sectionId, image);

        ImageBlockRequest captionOnly = imageRequest(image);
        captionOnly.setCaption("Now with a caption");
        blockService.editBlock(lessonId, blockId, captionOnly);

        assertKept(image);
    }

    @Test
    void deletingABlockDeletesItsImage() {
        UUID lessonId = lesson();
        UUID sectionId = section(lessonId);
        Image image = saveImage(lessonId);
        UUID blockId = imageBlock(lessonId, sectionId, image);

        blockService.deleteBlock(lessonId, blockId);

        assertDeleted(image);
    }

    @Test
    void deletingASectionDeletesTheImagesOfItsBlocks() {
        UUID lessonId = lesson();
        UUID sectionId = section(lessonId);
        Image first = saveImage(lessonId);
        Image second = saveImage(lessonId);
        imageBlock(lessonId, sectionId, first);
        imageBlock(lessonId, sectionId, second);

        sectionService.deleteSection(lessonId, sectionId);

        assertDeleted(first);
        assertDeleted(second);
    }

    // The same picture in two blocks stays while either still shows it.
    @Test
    void anImageTwoBlocksShowStaysUntilBothLetItGo() {
        UUID lessonId = lesson();
        UUID sectionId = section(lessonId);
        Image image = saveImage(lessonId);
        UUID firstBlock = imageBlock(lessonId, sectionId, image);
        UUID secondBlock = imageBlock(lessonId, sectionId, image);

        blockService.deleteBlock(lessonId, firstBlock);
        assertKept(image);

        blockService.deleteBlock(lessonId, secondBlock);
        assertDeleted(image);
    }

    // ============================================
    // Published Lessons
    // ============================================

    @Test
    void aSwappedImageStaysWhileReadersSeeItThenGoesOnPublish() {
        UUID lessonId = readyLesson();
        UUID sectionId = section(lessonId);
        Image first = saveImage(lessonId);
        Image second = saveImage(lessonId);
        UUID blockId = imageBlock(lessonId, sectionId, first);
        publishService.publish(lessonId);

        blockService.editBlock(lessonId, blockId, imageRequest(second));
        // The published copy still shows the first image.
        assertKept(first);

        publishService.publish(lessonId);
        assertDeleted(first);
        assertKept(second);
    }

    @Test
    void unpublishingAndArchivingKeepTheImagesTheDraftUses() {
        UUID lessonId = readyLesson();
        Image image = saveImage(lessonId);
        imageBlock(lessonId, section(lessonId), image);
        publishService.publish(lessonId);

        lessonService.changeStatus(lessonId, LessonStatus.DRAFT);
        assertKept(image);

        publishService.publish(lessonId);
        lessonService.changeStatus(lessonId, LessonStatus.ARCHIVED);
        assertKept(image);
    }

    // Swapped out of the draft but still in the copy: unpublishing lets it go.
    @Test
    void unpublishingDeletesAnImageOnlyThePublishedCopyShowed() {
        UUID lessonId = readyLesson();
        UUID sectionId = section(lessonId);
        Image first = saveImage(lessonId);
        Image second = saveImage(lessonId);
        UUID blockId = imageBlock(lessonId, sectionId, first);
        publishService.publish(lessonId);
        blockService.editBlock(lessonId, blockId, imageRequest(second));

        lessonService.changeStatus(lessonId, LessonStatus.DRAFT);

        assertDeleted(first);
        assertKept(second);
    }

    // ============================================
    // Uploads Not Yet In A Block
    // ============================================

    // Uploaded, about to go into a block, when another edit lets an image go.
    @Test
    void aNewUploadIsNeverDeletedByAnotherChange() {
        UUID lessonId = lesson();
        UUID sectionId = section(lessonId);
        Image inBlock = saveImage(lessonId);
        Image justUploaded = saveImage(lessonId);
        UUID blockId = imageBlock(lessonId, sectionId, inBlock);

        blockService.deleteBlock(lessonId, blockId);

        assertDeleted(inBlock);
        assertKept(justUploaded);
    }

    // ============================================
    // Nightly Clean-Up
    // ============================================

    @Test
    void aFailedDeleteKeepsTheImageAndTheNightlyCleanUpTriesAgain() {
        UUID lessonId = lesson();
        UUID sectionId = section(lessonId);
        Image image = saveImage(lessonId);
        UUID blockId = imageBlock(lessonId, sectionId, image);
        doThrow(new IllegalStateException("Cloudinary is down")).when(storage).delete(image.getProviderId());

        blockService.deleteBlock(lessonId, blockId);
        // Still there, so it isn't lost: only the row can lead back to the file.
        assertThat(imageRepository.findById(image.getId())).isPresent();

        Mockito.reset(storage);
        makeOlderThanADay(image);
        imageCleanup.deleteLeftoverImages();

        assertDeleted(image);
    }

    @Test
    void theNightlyCleanUpDeletesOnlyOldUploadsNothingUses() {
        UUID lessonId = readyLesson();
        UUID sectionId = section(lessonId);
        Image leftBehind = saveImage(lessonId);
        Image recent = saveImage(lessonId);
        Image inDraft = saveImage(lessonId);
        Image inCopyOnly = saveImage(lessonId);
        UUID blockId = imageBlock(lessonId, sectionId, inCopyOnly);
        publishService.publish(lessonId);
        blockService.editBlock(lessonId, blockId, imageRequest(inDraft));
        makeOlderThanADay(leftBehind);
        makeOlderThanADay(inDraft);
        makeOlderThanADay(inCopyOnly);

        imageCleanup.deleteLeftoverImages();

        assertDeleted(leftBehind);
        // Less than a day old: it may be about to go into a block.
        assertKept(recent);
        assertKept(inDraft);
        // Readers still see it.
        assertKept(inCopyOnly);
    }

    // ============================================
    // Helpers
    // ============================================

    private void assertDeleted(Image image) {
        verify(storage).delete(image.getProviderId());
        assertThat(imageRepository.findById(image.getId())).isEmpty();
    }

    private void assertKept(Image image) {
        verify(storage, never()).delete(image.getProviderId());
        assertThat(imageRepository.findById(image.getId())).isPresent();
    }

    // A draft with no details, for changes that never publish.
    private UUID lesson() {
        LessonRequest request = new LessonRequest();
        request.setTitle("Image clean-up test");
        request.setSlug("image-cleanup-" + UUID.randomUUID());
        return lessonService.createLesson(request).getId();
    }

    // A draft with every detail publishing needs.
    private UUID readyLesson() {
        LessonRequest request = new LessonRequest();
        request.setTitle("Image clean-up test");
        request.setSlug("image-cleanup-" + UUID.randomUUID());
        request.setSummary("Pictures that come and go.");
        request.setArea(Area.FRONT_END);
        return lessonService.createLesson(request).getId();
    }

    private UUID section(UUID lessonId) {
        SectionRequest request = new SectionRequest();
        request.setTitle("Pictures");
        return sectionService.addSection(lessonId, request).getId();
    }

    private UUID imageBlock(UUID lessonId, UUID sectionId, Image image) {
        return blockService.addBlock(lessonId, sectionId, imageRequest(image)).getId();
    }

    private static ImageBlockRequest imageRequest(Image image) {
        ImageBlockRequest request = new ImageBlockRequest();
        request.setImageId(image.getId());
        request.setDescription("A picture for the test.");
        return request;
    }

    // An image as if uploaded to the lesson; the upload itself is tested on its own.
    private Image saveImage(UUID lessonId) {
        UUID documentId = lessonRepository.findById(lessonId).orElseThrow().getDocument().getId();
        return imageRepository.save(new Image(
            documentId,
            "abodebase/test/" + UUID.randomUUID(),
            "https://res.cloudinary.com/demo/image/upload/test.webp",
            800,
            600,
            12_345,
            ImageFormat.WEBP
        ));
    }

    private void makeOlderThanADay(Image image) {
        transaction.executeWithoutResult(status -> entityManager
            .createNativeQuery("UPDATE images SET created_at = :createdAt WHERE id = :id")
            .setParameter("createdAt", LocalDateTime.now().minusDays(2))
            .setParameter("id", image.getId())
            .executeUpdate());
    }
}
