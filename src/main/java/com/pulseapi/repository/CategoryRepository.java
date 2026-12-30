package com.pulseapi.repository;

import com.pulseapi.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data generates the implementation at startup. Extending
 * {@link JpaRepository} already provides save, findById, findAll, deleteById
 * and more; no SQL is written by hand.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** Derived query: Spring Data builds the SQL from the method name. */
    boolean existsByNameIgnoreCase(String name);

    /** Same check, ignoring one record, so a category can keep its own name on update. */
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
