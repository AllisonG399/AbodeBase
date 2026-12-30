package com.abodebase.api.content.service;

import com.abodebase.api.content.entity.Image;
import com.abodebase.api.content.repository.ImageRepository;
import com.abodebase.api.content.service.image.ImageStorage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Deletes images nothing uses any more, from Cloudinary and the database
 * (AGENTS.md): an image goes only when neither a draft block nor a published
 * copy shows it.
 *
 * A change names the images it let go (release). They are checked only after
 * that change is saved, in a transaction of their own, so a slow or failing
 * Cloudinary never stops an edit, and only those images are looked at: a new
 * upload that isn't in a block yet is never touched. The nightly clean-up
 * catches what that missed: deletions that failed, and uploads that never
 * reached a block within a day.
 */
@Service
public class ImageCleanupService {

    private static final Logger log = LoggerFactory.getLogger(ImageCleanupService.class);

    // An upload this old that no block uses was left behind.
    static final Duration UNUSED_UPLOAD_AGE = Duration.ofDays(1);

    private final ImageRepository imageRepository;
    private final ImageStorage storage;
    private final ApplicationEventPublisher events;

    public ImageCleanupService(
        ImageRepository imageRepository,
        ImageStorage storage,
        ApplicationEventPublisher events
    ) {
        this.imageRepository = imageRepository;
        this.storage = storage;
        this.events = events;
    }

    // Called inside a change: the images are checked once it is saved.
    public void release(Collection<UUID> imageIds) {
        if (!imageIds.isEmpty()) {
            events.publishEvent(new ImagesReleased(Set.copyOf(imageIds)));
        }
    }

    // Only after the change is saved; if it is rolled back, nothing happens.
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onImagesReleased(ImagesReleased released) {
        deleteUnused(imageRepository.findUnusedAmong(released.imageIds()));
    }

    @Scheduled(cron = "${abodebase.image-cleanup.cron:0 30 3 * * *}")
    @Transactional
    public void deleteLeftoverImages() {
        List<Image> leftovers =
            imageRepository.findUnusedCreatedBefore(LocalDateTime.now().minus(UNUSED_UPLOAD_AGE));
        int deleted = deleteUnused(leftovers);
        log.info("Image clean-up deleted {} of {} unused images", deleted, leftovers.size());
    }

    // ============================================
    // Helpers
    // ============================================

    // The file goes first: if the row went first and Cloudinary then failed,
    // nothing would ever find the file again. A failure keeps the row, so the
    // nightly clean-up tries again.
    private int deleteUnused(List<Image> images) {
        int deleted = 0;
        for (Image image : images) {
            try {
                storage.delete(image.getProviderId());
            } catch (RuntimeException exception) {
                log.warn("Could not delete image {} from storage; the nightly clean-up will retry", image.getId(), exception);
                continue;
            }
            imageRepository.delete(image);
            deleted++;
            log.info("Image {} deleted: nothing uses it", image.getId());
        }
        return deleted;
    }
}
