package com.pulseapi.controller;

import com.pulseapi.config.OpenApiConfig;
import com.pulseapi.dto.CategoryPatchRequest;
import com.pulseapi.dto.CategoryRequest;
import com.pulseapi.dto.CategoryResponse;
import com.pulseapi.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * HTTP layer for categories: maps URL + method to a service call and chooses
 * the status code. {@code @RestController} means return values are written
 * as JSON. The io.swagger annotations only describe the endpoints for
 * Swagger UI; they do not change behaviour.
 */
@RestController
@RequestMapping("/api/v1/categories")
@Tag(name = "Categories", description = "Groups that products belong to")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @Operation(operationId = "listCategories", summary = "List all categories", description = "Returns every category. An empty array if there are none.")
    @ApiResponse(responseCode = "200", description = "The list of categories")
    @GetMapping
    public List<CategoryResponse> list() {
        return service.findAll();
    }

    @Operation(operationId = "getCategory", summary = "Get one category")
    @ApiResponse(responseCode = "200", description = "The category")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @GetMapping("/{id}")
    public CategoryResponse get(@Parameter(description = "Category id", example = "1") @PathVariable Long id) {
        return service.findById(id);
    }

    @Operation(operationId = "createCategory", summary = "Create a category",
            description = "The name must be unique, ignoring case and surrounding spaces.")
    @ApiResponse(responseCode = "201", description = "Created",
            headers = @Header(name = "Location", description = "URL of the new category"))
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.VALIDATION_ERROR)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.DUPLICATE)
    @PostMapping
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(operationId = "replaceCategory", summary = "Replace a category",
            description = "Full update: every field is overwritten. A description left out becomes null.")
    @ApiResponse(responseCode = "200", description = "The category after the update")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.VALIDATION_ERROR)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.DUPLICATE)
    @PutMapping("/{id}")
    public CategoryResponse replace(
            @Parameter(description = "Category id", example = "1") @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        return service.replace(id, request);
    }

    @Operation(operationId = "patchCategory", summary = "Update part of a category",
            description = "Partial update: only the fields sent are changed. A null or missing field is left as it is.")
    @ApiResponse(responseCode = "200", description = "The category after the update")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.VALIDATION_ERROR)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.DUPLICATE)
    @PatchMapping("/{id}")
    public CategoryResponse patch(
            @Parameter(description = "Category id", example = "1") @PathVariable Long id,
            @Valid @RequestBody CategoryPatchRequest request) {
        return service.patch(id, request);
    }

    @Operation(operationId = "deleteCategory", summary = "Delete a category",
            description = "Refused with 409 while any product still belongs to the category.")
    @ApiResponse(responseCode = "204", description = "Deleted. No response body.")
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.IN_USE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Category id", example = "1") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
