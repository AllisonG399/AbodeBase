package com.abodebase.api.content.service;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Makes web-address slugs for topics (ADR-0016).
 */
final class Slugs {

    private Slugs() {
    }

    // "Spring Boot" -> "spring-boot", "C++" -> "c-plus-plus", "C#" -> "c-sharp", "Node.js" -> "node-js"
    static String forTopic(String name) {
        String spelled = name
            .toLowerCase(Locale.ROOT)
            .replace("+", " plus ")
            .replace("#", " sharp ");

        // Turns accented letters into plain ones, so "Café" becomes "cafe".
        String plain = Normalizer
            .normalize(spelled, Normalizer.Form.NFKD)
            .replaceAll("\\p{M}", "");

        return plain
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("^-|-$", "");
    }
}
