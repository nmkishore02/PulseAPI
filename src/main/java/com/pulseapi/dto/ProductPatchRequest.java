package com.pulseapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * JSON body for PATCH of a product. Every field is optional; a field that is
 * present must obey the same rules as on create. Typical use: change only
 * the price, or only the stock quantity.
 */
@Schema(description = "Body for a partial update. Send only the fields to change, e.g. just the stock quantity.")
public record ProductPatchRequest(

        @Size(min = 3, max = 20, message = "sku must be between 3 and 20 characters")
        @Pattern(regexp = "^[A-Z0-9]+(-[A-Z0-9]+)*$",
                message = "sku may contain only letters, digits and single hyphens between them")
        @Schema(description = "Stock Keeping Unit. Unique, 3 to 20 characters: letters, digits and single hyphens. Stored in upper case.", example = "ELEC-001")
        String sku,

        @Pattern(regexp = ".*\\S.*", message = "name must not be blank")
        @Size(min = 2, max = 100, message = "name must be between 2 and 100 characters")
        @Schema(description = "Product name, 2 to 100 characters.", example = "Smartphone X")
        String name,

        @Size(max = 500, message = "description must be at most 500 characters")
        @Schema(description = "Optional free text, at most 500 characters.", example = "6.1 inch display, 128 GB")
        String description,

        @DecimalMin(value = "0.01", message = "price must be at least 0.01")
        @DecimalMax(value = "9999999.99", message = "price must be at most 9999999.99")
        @Digits(integer = 7, fraction = 2, message = "price may have at most 2 decimal places")
        @Schema(description = "Unit price, 0.01 to 9999999.99, at most 2 decimal places.", example = "499.99")
        BigDecimal price,

        @Min(value = 0, message = "stockQuantity must be 0 or greater")
        @Max(value = 1_000_000, message = "stockQuantity must be at most 1000000")
        @Schema(description = "Units in stock, whole number from 0 to 1000000.", example = "25")
        Integer stockQuantity,

        @Schema(description = "Id of an existing category.", example = "1")
        Long categoryId) {

    public ProductPatchRequest {
        sku = sku == null ? null : sku.trim().toUpperCase();
        name = name == null ? null : name.trim();
    }
}
