package com.toolrental.service;

import com.toolrental.entity.Category;
import com.toolrental.repository.CategoryRepository;
import com.toolrental.repository.ItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * CategoryService
 *
 * Business logic layer for category management.
 * Handles CRUD operations, validation, and constraints for item categories.
 *
 * Key validation:
 * - Category names must be unique
 * - Category names must be 2-255 characters
 * - Cannot delete category if items exist in it
 *
 * Methods:
 * - CRUD: getAllCategories, getCategoryById, createCategory, updateCategory, deleteCategory
 * - Search: searchCategories, getCategoriesList
 * - Validation: categoryExists, canDeleteCategory
 */
@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    /**
     * Constructor with dependency injection
     *
     * @param categoryRepository Spring Data JPA repository for Category entity
     * @param itemRepository repository to check if items exist in category
     */
    public CategoryService(CategoryRepository categoryRepository, ItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    /**
     * Get all categories with pagination, sorted by name
     *
     * @param pageable pagination information (page, size, sort)
     * @return Page of categories
     */
    @Transactional(readOnly = true)
    public Page<Category> getAllCategories(Pageable pageable) {
        return categoryRepository.findAllByOrderByName(pageable);
    }

    /**
     * Get all categories as a simple list sorted by name
     * Useful for dropdown/select components
     *
     * @return List of all categories sorted by name
     */
    @Transactional(readOnly = true)
    public List<Category> getCategoriesList() {
        return categoryRepository.findAllByOrderByName();
    }

    /**
     * Get category by ID
     *
     * @param categoryId the category ID
     * @return Optional containing category if found
     */
    @Transactional(readOnly = true)
    public Optional<Category> getCategoryById(Integer categoryId) {
        return categoryRepository.findById(categoryId);
    }

    /**
     * Get category by name
     *
     * @param name the category name
     * @return Optional containing category if found
     */
    @Transactional(readOnly = true)
    public Optional<Category> getCategoryByName(String name) {
        return categoryRepository.findByName(name);
    }

    /**
     * Search categories by name and description
     *
     * @param searchTerm search term to find in name or description
     * @param pageable pagination information
     * @return Page of categories matching search term
     */
    @Transactional(readOnly = true)
    public Page<Category> searchCategories(String searchTerm, Pageable pageable) {
        return categoryRepository.searchByNameOrDescription(searchTerm, pageable);
    }

    /**
     * Create a new category
     *
     * Validates:
     * - Category name is not blank
     * - Category name length (2-255 characters)
     * - Category name is unique
     *
     * @param category the category object with name and optional description
     * @return the created category
     * @throws IllegalArgumentException if validation fails
     */
    public Category createCategory(Category category) {
        // Validate name
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required");
        }

        if (category.getName().length() < 2 || category.getName().length() > 255) {
            throw new IllegalArgumentException("Category name must be between 2 and 255 characters");
        }

        // Check for duplicate name
        if (categoryRepository.existsByName(category.getName())) {
            throw new IllegalArgumentException("Category name already exists: " + category.getName());
        }

        return categoryRepository.save(category);
    }

    /**
     * Update category information
     *
     * Can update: name, description
     * Validates uniqueness of new name if changed
     *
     * @param categoryId the category ID to update
     * @param updatedCategory category object with new values
     * @return the updated category
     * @throws IllegalArgumentException if category not found or validation fails
     */
    public Category updateCategory(Integer categoryId, Category updatedCategory) {
        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new IllegalArgumentException("Category not found: " + categoryId));

        // Update name if provided and different
        if (updatedCategory.getName() != null && !updatedCategory.getName().equals(category.getName())) {
            // Validate new name
            if (updatedCategory.getName().length() < 2 || updatedCategory.getName().length() > 255) {
                throw new IllegalArgumentException("Category name must be between 2 and 255 characters");
            }

            // Check for duplicate
            if (categoryRepository.existsByName(updatedCategory.getName())) {
                throw new IllegalArgumentException("Category name already exists: " + updatedCategory.getName());
            }

            category.setName(updatedCategory.getName());
        }

        // Update description if provided
        if (updatedCategory.getDescription() != null) {
            category.setDescription(updatedCategory.getDescription());
        }

        return categoryRepository.save(category);
    }

    /**
     * Delete category (soft delete)
     *
     * Prevents deletion if items exist in this category
     * This is a business rule to maintain referential integrity
     *
     * @param categoryId the category ID to delete
     * @throws IllegalArgumentException if category not found or has items
     */
    public void deleteCategory(Integer categoryId) {
        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new IllegalArgumentException("Category not found: " + categoryId));

        // Check if category has items
        long itemCount = itemRepository.countByCategory_CategoryId(categoryId);
        if (itemCount > 0) {
            throw new IllegalArgumentException("Cannot delete category with " + itemCount + " items. Delete items first.");
        }

        categoryRepository.delete(category);
    }

    /**
     * Check if category exists by ID
     *
     * @param categoryId the category ID
     * @return true if category exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean categoryExists(Integer categoryId) {
        return categoryRepository.existsById(categoryId);
    }

    /**
     * Check if category exists by name
     *
     * @param name the category name
     * @return true if category exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean categoryNameExists(String name) {
        return categoryRepository.existsByName(name);
    }

    /**
     * Check if category can be deleted (no items in it)
     *
     * @param categoryId the category ID
     * @return true if category can be deleted, false if items exist
     */
    @Transactional(readOnly = true)
    public boolean canDeleteCategory(Integer categoryId) {
        long itemCount = itemRepository.countByCategory_CategoryId(categoryId);
        return itemCount == 0;
    }

    /**
     * Get count of items in a category
     *
     * @param categoryId the category ID
     * @return number of items in the category
     */
    @Transactional(readOnly = true)
    public long getItemCount(Integer categoryId) {
        return itemRepository.countByCategory_CategoryId(categoryId);
    }

    /**
     * Get count of in-stock items in a category
     *
     * @param categoryId the category ID
     * @return number of in-stock items in the category
     */
    @Transactional(readOnly = true)
    public long getInStockItemCount(Integer categoryId) {
        return itemRepository.countInStockByCategory(categoryId);
    }
}
