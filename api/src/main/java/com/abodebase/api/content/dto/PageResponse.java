package com.abodebase.api.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * One page of a list. Every list endpoint is paginated, so none can return
 * thousands of rows at once.
 */
public class PageResponse<T> {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private List<T> items;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private int page;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private int size;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long totalItems;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private int totalPages;

    public PageResponse(
        List<T> items,
        int page,
        int size,
        long totalItems,
        int totalPages
    ) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalItems = totalItems;
        this.totalPages = totalPages;
    }

    // Turns a page of entities into a page of DTOs.
    public static <E, T> PageResponse<T> from(Page<E> page, Function<E, T> toDto) {
        return new PageResponse<>(
            page.getContent().stream().map(toDto).toList(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages()
        );
    }

    // ============================================
    // Getters
    // ============================================

    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public int getTotalPages() {
        return totalPages;
    }
}
