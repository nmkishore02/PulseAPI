package com.pulseapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JSON body for POST (create) and PUT (full replace).
 * The annotations are Bean Validation rules; they are checked before the
 * controller method runs because the parameter is marked {@code @Valid}.
 */
@Schema(description = "Body for creating or fully replacing a category.")
public record CategoryRequest(

        @NotBlank(message = "name is required")
        @Size(min = 2, max = 50, message = "name must be between 2 and 50 characters")
        @Schema(description = "Category name. Unique, 2 to 50 characters.", example = "Electronics", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @Size(max = 255, message = "description must be at most 255 characters")
        @Schema(description = "Optional free text, at most 255 characters.", example = "Phones, laptops and accessories")
        String description) {

    /** Surrounding spaces are removed first, so the rules apply to the real name. */
    public CategoryRequest {
        name = name == null ? null : name.trim();
    }
}
