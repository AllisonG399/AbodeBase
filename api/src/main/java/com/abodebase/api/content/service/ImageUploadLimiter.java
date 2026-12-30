package com.abodebase.api.content.service;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * At most 30 uploads an hour (threat model A7), so a stolen admin session or
 * a stuck script can't use up the free Cloudinary credits. There is one
 * admin, so one count. Held in memory like the login limits (known gap 12).
 */
@Component
public class ImageUploadLimiter {

    static final int MAX_UPLOADS = 30;

    private static final Duration WINDOW = Duration.ofHours(1);

    private final Deque<Instant> uploads = new ArrayDeque<>();

    // Counts the upload, or answers false when the hour's uploads are used up.
    public synchronized boolean tryUpload() {
        Instant now = Instant.now();
        while (!uploads.isEmpty() && uploads.peekFirst().isBefore(now.minus(WINDOW))) {
            uploads.removeFirst();
        }
        if (uploads.size() >= MAX_UPLOADS) {
            return false;
        }
        uploads.addLast(now);
        return true;
    }

    public synchronized void reset() {
        uploads.clear();
    }
}
