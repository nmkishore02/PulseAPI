package com.pulseapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.pulseapi.entity.Category;
import java.time.Instant;

/**
 * JSON returned to the client. Keeping it separate from the entity means the
 * API contract does not change just because the table does.
 */
@Schema(description = "A category as returned by the API.")
public record CategoryResponse(
        @Schema(description = "Generated id.", example = "1")
        Long id,
        @Schema(description = "Category name.", example = "Electronics")
        String name,
        @Schema(description = "Description, or null.", example = "Phones, laptops and accessories")
        String description,
        @Schema(description = "When the record was created (UTC).", example = "2026-12-30T10:15:30.123Z")
        Instant createdAt,
        @Schema(description = "When the record was last changed (UTC).", example = "2026-12-30T10:15:30.123Z")
        Instant updatedAt) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getCreatedAt(),
                category.getUpdatedAt());
    }
}
