package com.abodebase.api.content.dto;

/**
 * The image files the API accepts (ADR-0007), each recognized by its first
 * bytes, never by its name. Never SVG, which can carry scripts.
 */
public enum ImageFormat {
    PNG,
    JPEG,
    WEBP
}
