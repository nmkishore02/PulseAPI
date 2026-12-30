package com.pulseapi.service;

import com.pulseapi.dto.PageResponse;
import com.pulseapi.dto.ProductPatchRequest;
import com.pulseapi.dto.ProductRequest;
import com.pulseapi.dto.ProductResponse;
import com.pulseapi.entity.Category;
import com.pulseapi.entity.Product;
import com.pulseapi.exception.BadRequestException;
import com.pulseapi.exception.DuplicateResourceException;
import com.pulseapi.exception.ResourceNotFoundException;
import com.pulseapi.repository.CategoryRepository;
import com.pulseapi.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business logic for products. */
@Service
@Transactional
public class ProductService {

    /** Only these fields may be sorted on; anything else is rejected with 400. */
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "sku", "name", "price", "stockQuantity", "createdAt");

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(
            int page, int size, String sort,
            Long categoryId, String search, BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BadRequestException("minPrice must not be greater than maxPrice");
        }
        String term = (search == null || search.isBlank()) ? null : escapeLike(search.trim());
        PageRequest pageable = PageRequest.of(page, size, parseSort(sort));
        return PageResponse.from(
                productRepository.search(categoryId, term, minPrice, maxPrice, pageable),
                ProductResponse::from);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductResponse.from(getOrThrow(id));
    }

    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySkuIgnoreCase(request.sku())) {
            throw new DuplicateResourceException("Product", "sku", request.sku());
        }
        Product product = new Product(
                request.sku(), request.name(), request.description(),
                request.price(), request.stockQuantity(), categoryOrThrow(request.categoryId()));
        return ProductResponse.from(productRepository.saveAndFlush(product));
    }

    /** PUT: every field is replaced. */
    public ProductResponse replace(Long id, ProductRequest request) {
        Product product = getOrThrow(id);
        ensureSkuFree(request.sku(), id);
        product.setSku(request.sku());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setCategory(categoryOrThrow(request.categoryId()));
        return ProductResponse.from(productRepository.saveAndFlush(product));
    }

    /** PATCH: only the fields present in the request are changed. */
    public ProductResponse patch(Long id, ProductPatchRequest request) {
        Product product = getOrThrow(id);
        if (request.sku() != null) {
            ensureSkuFree(request.sku(), id);
            product.setSku(request.sku());
        }
        if (request.name() != null) {
            product.setName(request.name());
        }
        if (request.description() != null) {
            product.setDescription(request.description());
        }
        if (request.price() != null) {
            product.setPrice(request.price());
        }
        if (request.stockQuantity() != null) {
            product.setStockQuantity(request.stockQuantity());
        }
        if (request.categoryId() != null) {
            product.setCategory(categoryOrThrow(request.categoryId()));
        }
        return ProductResponse.from(productRepository.saveAndFlush(product));
    }

    public void delete(Long id) {
        productRepository.delete(getOrThrow(id));
    }

    /**
     * In SQL LIKE, % means "any text" and _ means "any one character". A user
     * who searches for "50%" means the literal text, so both are escaped
     * (with ! as the escape character, which is escaped first).
     */
    private static String escapeLike(String term) {
        return term.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    /** Accepts "field" or "field,asc" or "field,desc". */
    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0].trim();
        String direction = parts.length > 1 ? parts[1].trim() : "asc";
        if (parts.length > 2 || !SORTABLE_FIELDS.contains(field)) {
            throw new BadRequestException(
                    "sort must be one of " + SORTABLE_FIELDS.stream().sorted().toList()
                            + ", optionally followed by ,asc or ,desc");
        }
        if (direction.equalsIgnoreCase("asc")) {
            return Sort.by(Sort.Direction.ASC, field);
        }
        if (direction.equalsIgnoreCase("desc")) {
            return Sort.by(Sort.Direction.DESC, field);
        }
        throw new BadRequestException("sort direction must be asc or desc");
    }

    private void ensureSkuFree(String sku, Long ownId) {
        if (productRepository.existsBySkuIgnoreCaseAndIdNot(sku, ownId)) {
            throw new DuplicateResourceException("Product", "sku", sku);
        }
    }

    /**
     * The category id comes from the request body, not the URL. A wrong value
     * there is a mistake in the request (400), not a missing page (404).
     */
    private Category categoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BadRequestException("Category with id " + categoryId + " does not exist"));
    }

    private Product getOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }
}
