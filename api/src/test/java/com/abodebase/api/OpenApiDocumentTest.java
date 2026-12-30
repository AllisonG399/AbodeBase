package com.abodebase.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Writes the OpenAPI document to api/openapi.json, the contract the website's
// types are generated from (ADR-0012). CI fails if the committed copy differs.
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentTest {

    private static final Path DOCUMENT = Path.of("openapi.json");

    @Autowired
    private MockMvc mockMvc;

    // ============================================
    // Write the Document
    // ============================================

    @Test
    void writesTheOpenApiDocument() throws Exception {

        String document = mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString(StandardCharsets.UTF_8);

        assertTrue(
            document.contains("\"/api/auth/login\""),
            "The document should describe the login endpoint"
        );

        // A field holding another object or null is "one of" the two
        // (OpenApiConfig.nullableReferences), never "type": "null" beside the
        // reference, which would type an image block's image as always there.
        String compact = document.replaceAll("\\s", "");
        assertTrue(
            compact.contains(
                "\"image\":{\"oneOf\":[{\"$ref\":\"#/components/schemas/ImageResponse\"},{\"type\":\"null\"}]}"
            ),
            "An image block's image should be the image or null"
        );

        // Same line endings on Windows and in CI, so the diff check is stable.
        String normalized = document.replace("\r\n", "\n").stripTrailing() + "\n";

        Files.writeString(DOCUMENT, normalized, StandardCharsets.UTF_8);
    }
}
