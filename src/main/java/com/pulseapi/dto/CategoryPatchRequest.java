package com.pulseapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * JSON body for PATCH (partial update). Every field is optional:
 * a field left out of the JSON arrives as null and is left unchanged.
 * A field that is present must still obey the same rules as on create
 * (Bean Validation skips these checks when the value is null).
 */
@Schema(description = "Body for a partial update. Send only the fields to change.")
public record CategoryPatchRequest(

        @Pattern(regexp = ".*\\S.*", message = "name must not be blank")
        @Size(min = 2, max = 50, message = "name must be between 2 and 50 characters")
        @Schema(description = "New name. Unique, 2 to 50 characters.", example = "Consumer Electronics")
        String name,

        @Size(max = 255, message = "description must be at most 255 characters")
        @Schema(description = "New description, at most 255 characters.", example = "Phones and laptops")
        String description) {

    /** Surrounding spaces are removed first, so the rules apply to the real name. */
    public CategoryPatchRequest {
        name = name == null ? null : name.trim();
    }
}
