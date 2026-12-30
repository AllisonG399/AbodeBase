package com.abodebase.api.content.controller;

import com.abodebase.api.content.dto.ImageResponse;
import com.abodebase.api.content.service.ImageService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * Uploads an image to a lesson, for an image block to show. The file is sent
 * as a form with one "file" part; only the admin reaches /api/admin/**.
 */
@RestController
@RequestMapping("/api/admin/lessons/{lessonId}/images")
public class AdminImageController {

    private final ImageService imageService;

    public AdminImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ImageResponse upload(
        @PathVariable UUID lessonId,
        @RequestParam("file") MultipartFile file
    ) throws IOException {
        return imageService.upload(lessonId, file.getBytes());
    }
}
