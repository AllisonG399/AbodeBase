package com.abodebase.api.content.dto;


import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * The choices for the Learn page's filters: only areas and topics that
 * published lessons use, so no filter ever leads to an empty list.
 */
public class LessonFiltersResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Area> areas;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private List<TopicResponse> topics;

    public LessonFiltersResponse(List<Area> areas, List<TopicResponse> topics) {
        this.areas = areas;
        this.topics = topics;
    }

    // ============================================
    // Getters
    // ============================================

    public List<Area> getAreas() {
        return areas;
    }

    public List<TopicResponse> getTopics() {
        return topics;
    }
}
