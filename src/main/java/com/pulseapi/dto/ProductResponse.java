package com.pulseapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.pulseapi.entity.Product;
import java.math.BigDecimal;
import java.time.Instant;

/** JSON returned for a product, with a short summary of its category. */
@Schema(description = "A product as returned by the API.")
public record ProductResponse(
        @Schema(description = "Generated id.", example = "1")
        Long id,
        @Schema(description = "Stock Keeping Unit.", example = "ELEC-001")
        String sku,
        @Schema(description = "Product name.", example = "Smartphone X")
        String name,
        @Schema(description = "Description, or null.", example = "6.1 inch display, 128 GB")
        String description,
        @Schema(description = "Unit price, always with 2 decimal places.", example = "499.99")
        BigDecimal price,
        @Schema(description = "Units in stock.", example = "25")
        Integer stockQuantity,
        @Schema(description = "The category this product belongs to.")
        CategorySummary category,
        @Schema(description = "When the record was created (UTC).", example = "2026-12-30T10:15:30.123Z")
        Instant createdAt,
        @Schema(description = "When the record was last changed (UTC).", example = "2026-12-30T10:15:30.123Z")
        Instant updatedAt) {

    public record CategorySummary(
            @Schema(description = "Category id.", example = "1") Long id,
            @Schema(description = "Category name.", example = "Electronics") String name) {
    }

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                new CategorySummary(product.getCategory().getId(), product.getCategory().getName()),
                product.getCreatedAt(),
                product.getUpdatedAt());
    }
}
