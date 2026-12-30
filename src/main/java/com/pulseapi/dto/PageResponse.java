package com.pulseapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

/**
 * One page of results plus the numbers a client needs to ask for the next.
 * Our own small shape, so the JSON does not depend on Spring's internal
 * Page class.
 *
 * @param page zero-based page number
 */
@Schema(description = "One page of results with paging information.")
public record PageResponse<T>(
        @Schema(description = "The items on this page.")
        List<T> content,
        @Schema(description = "Zero-based page number.", example = "0")
        int page,
        @Schema(description = "Requested page size.", example = "20")
        int size,
        @Schema(description = "Total matching records across all pages.", example = "42")
        long totalElements,
        @Schema(description = "Total number of pages.", example = "3")
        int totalPages,
        @Schema(description = "True on the first page.", example = "true")
        boolean first,
        @Schema(description = "True on the last page.", example = "false")
        boolean last) {

    public static <E, T> PageResponse<T> from(Page<E> page, Function<E, T> mapper) {
        return new PageResponse<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast());
    }
}
