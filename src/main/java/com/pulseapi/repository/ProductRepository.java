package com.pulseapi.repository;

import com.pulseapi.entity.Product;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);

    /** Used to refuse deleting a category that still has products. */
    boolean existsByCategoryId(Long categoryId);

    /**
     * One query for every filter combination: each condition is skipped when
     * its parameter is null. The Pageable adds LIMIT/OFFSET and ORDER BY, and
     * Spring Data runs a second COUNT query for the total.
     * The search text arrives with % and _ already escaped by the service, so
     * they are matched as ordinary characters rather than as LIKE wildcards.
     * EntityGraph loads each product's category in the same SELECT.
     */
    @EntityGraph(attributePaths = "category")
    @Query("""
            select p from Product p
            where (:categoryId is null or p.category.id = :categoryId)
              and (:search is null or lower(p.name) like lower(concat('%', :search, '%')) escape '!')
              and (:minPrice is null or p.price >= :minPrice)
              and (:maxPrice is null or p.price <= :maxPrice)
            """)
    Page<Product> search(
            @Param("categoryId") Long categoryId,
            @Param("search") String search,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable);
}
