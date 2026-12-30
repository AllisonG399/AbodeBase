package com.abodebase.api.content.validation;

import com.abodebase.api.content.dto.ImageFormat;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;

/**
 * Tells a PNG, JPEG or WebP file by its first bytes, never by its name or the
 * type the browser claims, which anyone can change (ADR-0007). Anything else,
 * SVG included, is not an image here.
 */
public final class ImageFormats {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] RIFF = "RIFF".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] WEBP = "WEBP".getBytes(StandardCharsets.US_ASCII);

    private ImageFormats() {
    }

    public static Optional<ImageFormat> detect(byte[] data) {
        if (startsWith(data, 0, PNG)) {
            return Optional.of(ImageFormat.PNG);
        }
        if (startsWith(data, 0, JPEG)) {
            return Optional.of(ImageFormat.JPEG);
        }
        // "RIFF", four bytes of length, then "WEBP".
        if (startsWith(data, 0, RIFF) && startsWith(data, 8, WEBP)) {
            return Optional.of(ImageFormat.WEBP);
        }
        return Optional.empty();
    }

    private static boolean startsWith(byte[] data, int offset, byte[] expected) {
        return data.length >= offset + expected.length
            && Arrays.equals(data, offset, offset + expected.length, expected, 0, expected.length);
    }
}
