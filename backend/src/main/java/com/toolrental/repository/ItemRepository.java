package com.toolrental.repository;

import com.toolrental.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ItemRepository
 *
 * Data access layer for Item entity.
 * Provides CRUD operations and custom queries for item management.
 *
 * Uses Spring Data JPA for database interactions.
 */
@Repository
public interface ItemRepository extends JpaRepository<Item, Integer> {

    /**
     * Find item by name
     * @param name the item name to search for
     * @return Optional containing the item if found
     */
    Optional<Item> findByName(String name);

    /**
     * Find all items with pagination sorted by name
     * @param pageable pagination information
     * @return Page of items
     */
    Page<Item> findAllByOrderByName(Pageable pageable);

    /**
     * Find items by category with pagination
     * @param categoryId the category ID
     * @param pageable pagination information
     * @return Page of items in the specified category
     */
    @Query("SELECT i FROM Item i WHERE i.category.categoryId = :categoryId ORDER BY i.name")
    Page<Item> findByCategoryIdOrderByName(@Param("categoryId") Integer categoryId, Pageable pageable);

    /**
     * Find items by category as a list
     * @param categoryId the category ID
     * @return List of items in the specified category
     */
    @Query("SELECT i FROM Item i WHERE i.category.categoryId = :categoryId ORDER BY i.name")
    List<Item> findByCategoryIdOrderByName(@Param("categoryId") Integer categoryId);

    /**
     * Find items with positive stock quantity
     * @param pageable pagination information
     * @return Page of items in stock
     */
    @Query("SELECT i FROM Item i WHERE i.stockQuantity > 0 ORDER BY i.name")
    Page<Item> findItemsInStock(Pageable pageable);

    /**
     * Find items in stock by category
     * @param categoryId the category ID
     * @param pageable pagination information
     * @return Page of in-stock items in the specified category
     */
    @Query("SELECT i FROM Item i WHERE i.category.categoryId = :categoryId AND i.stockQuantity > 0 ORDER BY i.name")
    Page<Item> findItemsInStockByCategory(@Param("categoryId") Integer categoryId, Pageable pageable);

    /**
     * Search items by name or description (case-insensitive)
     * @param searchTerm search term
     * @param pageable pagination information
     * @return Page of items matching search criteria
     */
    @Query("SELECT i FROM Item i WHERE LOWER(i.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(i.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) ORDER BY i.name")
    Page<Item> searchItems(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Search items by name or description within a category (case-insensitive)
     * @param searchTerm search term
     * @param categoryId the category ID
     * @param pageable pagination information
     * @return Page of items matching search criteria in the specified category
     */
    @Query("SELECT i FROM Item i WHERE i.category.categoryId = :categoryId AND (LOWER(i.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(i.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) ORDER BY i.name")
    Page<Item> searchItemsByCategory(@Param("searchTerm") String searchTerm, @Param("categoryId") Integer categoryId, Pageable pageable);

    /**
     * Count items by category
     * @param categoryId the category ID
     * @return number of items in the specified category
     */
    long countByCategory_CategoryId(Integer categoryId);

    /**
     * Count items in stock by category
     * @param categoryId the category ID
     * @return number of in-stock items in the specified category
     */
    @Query("SELECT COUNT(i) FROM Item i WHERE i.category.categoryId = :categoryId AND i.stockQuantity > 0")
    long countInStockByCategory(@Param("categoryId") Integer categoryId);
}
