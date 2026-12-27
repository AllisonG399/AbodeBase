package com.abodebase.api.content.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the topic slugs from ADR-0016.
 *
 * Tests Include:
 * Plain Names
 * Symbols
 * Accents And Spacing
 * Nothing Left
 */
class SlugsTest {

    // ============================================
    // Plain Names
    // ============================================

    @Test
    void plainNamesBecomeLowercaseWithHyphens() {
        assertThat(Slugs.forTopic("Spring Boot")).isEqualTo("spring-boot");
        assertThat(Slugs.forTopic("JavaScript")).isEqualTo("javascript");
    }

    // ============================================
    // Symbols
    // ============================================

    @Test
    void plusAndHashAreSpelledOut() {
        assertThat(Slugs.forTopic("C++")).isEqualTo("c-plus-plus");
        assertThat(Slugs.forTopic("C#")).isEqualTo("c-sharp");
    }

    @Test
    void dotsBecomeHyphens() {
        assertThat(Slugs.forTopic("Node.js")).isEqualTo("node-js");
    }

    // ============================================
    // Accents And Spacing
    // ============================================

    @Test
    void accentsAndExtraSpacesAreRemoved() {
        assertThat(Slugs.forTopic("Café")).isEqualTo("cafe");
        assertThat(Slugs.forTopic("  Spring   Boot  ")).isEqualTo("spring-boot");
    }

    // ============================================
    // Nothing Left
    // ============================================

    @Test
    void aNameWithNoLettersOrNumbersGivesAnEmptySlug() {
        assertThat(Slugs.forTopic("...")).isEmpty();
    }
}
