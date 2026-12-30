package com.abodebase.api.content.service.image;

/**
 * Where lesson images are kept. Behind this interface so another service can
 * replace Cloudinary if its free plan changes (ADR-0007).
 */
public interface ImageStorage {

    // Stores a file already checked to be a PNG, JPEG or WebP of at most 4 MB.
    StoredImage store(byte[] data);

    // Deletes the file. Deleting one that is already gone is not an error.
    void delete(String providerId);
}
