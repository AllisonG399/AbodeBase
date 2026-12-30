package com.abodebase.api.content.validation;

import com.abodebase.api.content.dto.ImageFormat;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks that a file is told by its first bytes, never its name: the three
 * formats are found, and anything else, SVG included, is not an image.
 *
 * Tests Include:
 * Finds Each Format
 * Refuses Everything Else
 */
class ImageFormatsTest {

    // ============================================
    // Finds Each Format
    // ============================================

    @Test
    void findsAPng() {
        assertThat(ImageFormats.detect(bytes(0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0, 0)))
            .contains(ImageFormat.PNG);
    }

    @Test
    void findsAJpeg() {
        assertThat(ImageFormats.detect(bytes(0xFF, 0xD8, 0xFF, 0xE0, 0, 0x10)))
            .contains(ImageFormat.JPEG);
    }

    @Test
    void findsAWebp() {
        assertThat(ImageFormats.detect(ascii("RIFF\u0024\u0000\u0000\u0000WEBPVP8 ")))
            .contains(ImageFormat.WEBP);
    }

    // ============================================
    // Refuses Everything Else
    // ============================================

    @Test
    void refusesAnSvgEvenNamedAsAnImage() {
        assertThat(ImageFormats.detect(ascii("<svg xmlns=\"http://www.w3.org/2000/svg\"><script/></svg>")))
            .isEmpty();
    }

    @Test
    void refusesAGif() {
        assertThat(ImageFormats.detect(ascii("GIF89a....."))).isEmpty();
    }

    // Another RIFF file, such as a WAV sound, is not a WebP.
    @Test
    void refusesARiffFileThatIsNotWebp() {
        assertThat(ImageFormats.detect(ascii("RIFF\u0024\u0000\u0000\u0000WAVEfmt "))).isEmpty();
    }

    @Test
    void refusesAFileTooShortToTell() {
        assertThat(ImageFormats.detect(bytes(0x89, 'P'))).isEmpty();
        assertThat(ImageFormats.detect(ascii("RIFF"))).isEmpty();
        assertThat(ImageFormats.detect(new byte[0])).isEmpty();
    }

    // ============================================
    // Helpers
    // ============================================

    private static byte[] bytes(int... values) {
        byte[] data = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            data[i] = (byte) values[i];
        }
        return data;
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.ISO_8859_1);
    }
}
