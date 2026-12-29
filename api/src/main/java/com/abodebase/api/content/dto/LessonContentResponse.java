package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Everything the editor shows for a lesson's body: the draft sections in
 * order, each with its blocks in order.
 */
public class LessonContentResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private final List<SectionContentResponse> sections;

    public LessonContentResponse(List<SectionContentResponse> sections) {
        this.sections = sections;
    }

    public List<SectionContentResponse> getSections() {
        return sections;
    }
}
