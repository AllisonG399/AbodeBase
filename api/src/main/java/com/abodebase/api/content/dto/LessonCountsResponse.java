package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * How many lessons the admin has in each status, for the library's filter links.
 */
public class LessonCountsResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long all;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long draft;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long published;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long archived;

    public LessonCountsResponse(long all, long draft, long published, long archived) {
        this.all = all;
        this.draft = draft;
        this.published = published;
        this.archived = archived;
    }

    // ============================================
    // Getters
    // ============================================

    public long getAll() {
        return all;
    }

    public long getDraft() {
        return draft;
    }

    public long getPublished() {
        return published;
    }

    public long getArchived() {
        return archived;
    }
}
