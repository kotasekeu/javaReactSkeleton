package com.toolrental.repository;

import com.toolrental.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * CategoryRepository
 *
 * Data access layer for Category entity.
 * Provides CRUD operations and custom queries for category management.
 *
 * Uses Spring Data JPA for database interactions.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {

    /**
     * Find category by name
     * @param name the category name to search for
     * @return Optional containing the category if found
     */
    Optional<Category> findByName(String name);

    /**
     * Check if category exists by name
     * @param name the category name to check
     * @return true if category exists, false otherwise
     */
    boolean existsByName(String name);

    /**
     * Get all categories with pagination sorted by name
     * @param pageable pagination information
     * @return Page of categories
     */
    Page<Category> findAllByOrderByName(Pageable pageable);

    /**
     * Get all categories as a list sorted by name
     * @return List of all categories sorted by name
     */
    List<Category> findAllByOrderByName();

    /**
     * Search categories by name (case-insensitive)
     * @param searchTerm search term for category name
     * @param pageable pagination information
     * @return Page of categories matching search criteria
     */
    @Query("SELECT c FROM Category c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Category> searchByName(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Search categories by name or description (case-insensitive)
     * @param searchTerm search term
     * @param pageable pagination information
     * @return Page of categories matching search criteria
     */
    @Query("SELECT c FROM Category c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(c.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Category> searchByNameOrDescription(@Param("searchTerm") String searchTerm, Pageable pageable);
}
