package com.pulseapi.service;

import com.pulseapi.dto.CategoryPatchRequest;
import com.pulseapi.dto.CategoryRequest;
import com.pulseapi.dto.CategoryResponse;
import com.pulseapi.entity.Category;
import com.pulseapi.exception.DuplicateResourceException;
import com.pulseapi.exception.ResourceInUseException;
import com.pulseapi.exception.ResourceNotFoundException;
import com.pulseapi.repository.CategoryRepository;
import com.pulseapi.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for categories. The controller never touches the repository
 * directly; it asks this class, which keeps rules in one place.
 */
@Service
@Transactional
public class CategoryService {

    private final CategoryRepository repository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return repository.findAll().stream().map(CategoryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        return CategoryResponse.from(getOrThrow(id));
    }

    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Category", "name", name);
        }
        Category saved = repository.saveAndFlush(new Category(name, request.description()));
        return CategoryResponse.from(saved);
    }

    /** PUT: every field is replaced, so a missing description becomes null. */
    public CategoryResponse replace(Long id, CategoryRequest request) {
        Category category = getOrThrow(id);
        String name = request.name().trim();
        ensureNameFree(name, id);
        category.setName(name);
        category.setDescription(request.description());
        return CategoryResponse.from(repository.saveAndFlush(category));
    }

    /** PATCH: only the fields present in the request are changed. */
    public CategoryResponse patch(Long id, CategoryPatchRequest request) {
        Category category = getOrThrow(id);
        if (request.name() != null) {
            String name = request.name().trim();
            ensureNameFree(name, id);
            category.setName(name);
        }
        if (request.description() != null) {
            category.setDescription(request.description());
        }
        return CategoryResponse.from(repository.saveAndFlush(category));
    }

    /** A category that still has products cannot be deleted; they would be left without one. */
    public void delete(Long id) {
        Category category = getOrThrow(id);
        if (productRepository.existsByCategoryId(id)) {
            throw new ResourceInUseException(
                    "Category with id " + id + " still has products and cannot be deleted");
        }
        repository.delete(category);
    }

    /** A category may keep its own name, but may not take another category's. */
    private void ensureNameFree(String name, Long ownId) {
        if (repository.existsByNameIgnoreCaseAndIdNot(name, ownId)) {
            throw new DuplicateResourceException("Category", "name", name);
        }
    }

    private Category getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }
}
