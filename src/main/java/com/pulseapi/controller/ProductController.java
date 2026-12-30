package com.pulseapi.controller;

import com.pulseapi.config.OpenApiConfig;
import com.pulseapi.dto.PageResponse;
import com.pulseapi.dto.ProductPatchRequest;
import com.pulseapi.dto.ProductRequest;
import com.pulseapi.dto.ProductResponse;
import com.pulseapi.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** HTTP layer for products. */
@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "Items in the inventory, each belonging to one category")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    /**
     * Every query parameter is optional. {@code @RequestParam} reads them from
     * the URL; the constraint annotations reject out-of-range values with 400.
     */
    @Operation(operationId = "listProducts", summary = "List products",
            description = "Returns one page of products. All parameters are optional and can be combined. "
                    + "Example: `/api/v1/products?categoryId=1&search=phone&minPrice=10&maxPrice=500&sort=price,desc&size=10`")
    @ApiResponse(responseCode = "200", description = "One page of products")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.VALIDATION_ERROR)
    @GetMapping
    public PageResponse<ProductResponse> list(
            @Parameter(description = "Zero-based page number, 0 to 100000", example = "0")
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "page must be between 0 and 100000")
            @Max(value = 100_000, message = "page must be between 0 and 100000") int page,
            @Parameter(description = "Items per page, 1 to 100", example = "20")
            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "size must be between 1 and 100")
            @Max(value = 100, message = "size must be between 1 and 100") int size,
            @Parameter(description = "Field to sort by (id, sku, name, price, stockQuantity, createdAt), "
                    + "optionally followed by ,asc or ,desc", example = "price,desc")
            @RequestParam(defaultValue = "id,asc") String sort,
            @Parameter(description = "Only products in this category", example = "1")
            @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Only products whose name contains this text, ignoring case", example = "phone")
            @RequestParam(required = false) String search,
            @Parameter(description = "Lowest price to include", example = "10")
            @RequestParam(required = false)
            @DecimalMin(value = "0", message = "minPrice must be 0 or greater") BigDecimal minPrice,
            @Parameter(description = "Highest price to include", example = "500")
            @RequestParam(required = false)
            @DecimalMin(value = "0", message = "maxPrice must be 0 or greater") BigDecimal maxPrice) {
        return service.search(page, size, sort, categoryId, search, minPrice, maxPrice);
    }

    @Operation(operationId = "getProduct", summary = "Get one product")
    @ApiResponse(responseCode = "200", description = "The product")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @GetMapping("/{id}")
    public ProductResponse get(@Parameter(description = "Product id", example = "1") @PathVariable Long id) {
        return service.findById(id);
    }

    @Operation(operationId = "createProduct", summary = "Create a product",
            description = "The SKU must be unique (case is ignored) and `categoryId` must refer to an existing category.")
    @ApiResponse(responseCode = "201", description = "Created",
            headers = @Header(name = "Location", description = "URL of the new product"))
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.VALIDATION_ERROR)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.DUPLICATE)
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(operationId = "replaceProduct", summary = "Replace a product",
            description = "Full update: every field is overwritten. A description left out becomes null.")
    @ApiResponse(responseCode = "200", description = "The product after the update")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.VALIDATION_ERROR)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.DUPLICATE)
    @PutMapping("/{id}")
    public ProductResponse replace(
            @Parameter(description = "Product id", example = "1") @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        return service.replace(id, request);
    }

    @Operation(operationId = "patchProduct", summary = "Update part of a product",
            description = "Partial update: only the fields sent are changed. "
                    + "For example `{\"stockQuantity\": 18}` changes the stock and nothing else.")
    @ApiResponse(responseCode = "200", description = "The product after the update")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.VALIDATION_ERROR)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.DUPLICATE)
    @PatchMapping("/{id}")
    public ProductResponse patch(
            @Parameter(description = "Product id", example = "1") @PathVariable Long id,
            @Valid @RequestBody ProductPatchRequest request) {
        return service.patch(id, request);
    }

    @Operation(operationId = "deleteProduct", summary = "Delete a product")
    @ApiResponse(responseCode = "204", description = "Deleted. No response body.")
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Product id", example = "1") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
