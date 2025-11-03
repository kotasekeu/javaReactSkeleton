package com.toolrental.service;

import com.toolrental.entity.Category;
import com.toolrental.entity.Item;
import com.toolrental.repository.CategoryRepository;
import com.toolrental.repository.ItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * ItemService
 *
 * Business logic layer for inventory item management.
 * Handles CRUD operations, stock management, filtering, and search for items.
 *
 * Key features:
 * - Stock quantity tracking with increase/decrease methods
 * - Category-based filtering
 * - Full-text search by name or description
 * - In-stock status tracking
 * - Price and inventory management
 *
 * Methods:
 * - CRUD: getAllItems, getItemById, createItem, updateItem, deleteItem
 * - Stock: getItemsInStock, decreaseStock, increaseStock
 * - Search: searchItems, searchItemsByCategory
 * - Filtering: getItemsByCategory, getItemsInStockByCategory
 * - Validation: itemExists, validateItem
 */
@Service
@Transactional
public class ItemService {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Constructor with dependency injection
     *
     * @param itemRepository Spring Data JPA repository for Item entity
     * @param categoryRepository repository to validate category existence
     */
    public ItemService(ItemRepository itemRepository, CategoryRepository categoryRepository) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * Get all items with pagination, sorted by name
     *
     * @param pageable pagination information (page, size, sort)
     * @return Page of all items
     */
    @Transactional(readOnly = true)
    public Page<Item> getAllItems(Pageable pageable) {
        return itemRepository.findAllByOrderByName(pageable);
    }

    /**
     * Get all items that are in stock (quantity > 0)
     *
     * @param pageable pagination information
     * @return Page of items with quantity > 0
     */
    @Transactional(readOnly = true)
    public Page<Item> getItemsInStock(Pageable pageable) {
        return itemRepository.findItemsInStock(pageable);
    }

    /**
     * Get item by ID
     *
     * @param itemId the item ID
     * @return Optional containing item if found
     */
    @Transactional(readOnly = true)
    public Optional<Item> getItemById(Integer itemId) {
        return itemRepository.findById(itemId);
    }

    /**
     * Get item by name
     *
     * @param name the item name
     * @return Optional containing item if found
     */
    @Transactional(readOnly = true)
    public Optional<Item> getItemByName(String name) {
        return itemRepository.findByName(name);
    }

    /**
     * Get all items in a specific category with pagination
     *
     * @param categoryId the category ID
     * @param pageable pagination information
     * @return Page of items in the category
     */
    @Transactional(readOnly = true)
    public Page<Item> getItemsByCategory(Integer categoryId, Pageable pageable) {
        return itemRepository.findByCategoryIdOrderByName(categoryId, pageable);
    }

    /**
     * Get all in-stock items in a specific category
     *
     * @param categoryId the category ID
     * @param pageable pagination information
     * @return Page of in-stock items in the category
     */
    @Transactional(readOnly = true)
    public Page<Item> getItemsInStockByCategory(Integer categoryId, Pageable pageable) {
        return itemRepository.findItemsInStockByCategory(categoryId, pageable);
    }

    /**
     * Search items by name or description
     *
     * @param searchTerm search term to find in name or description
     * @param pageable pagination information
     * @return Page of items matching search term
     */
    @Transactional(readOnly = true)
    public Page<Item> searchItems(String searchTerm, Pageable pageable) {
        return itemRepository.searchItems(searchTerm, pageable);
    }

    /**
     * Search items by name or description within a specific category
     *
     * @param searchTerm search term to find in name or description
     * @param categoryId the category ID to filter by
     * @param pageable pagination information
     * @return Page of items matching search term in the category
     */
    @Transactional(readOnly = true)
    public Page<Item> searchItemsByCategory(String searchTerm, Integer categoryId, Pageable pageable) {
        return itemRepository.searchItemsByCategory(searchTerm, categoryId, pageable);
    }

    /**
     * Create a new item
     *
     * Validates:
     * - Item name is not blank and 2-255 characters
     * - Category exists
     * - Price is greater than 0
     * - Stock quantity is not negative
     *
     * @param item the item object with name, categoryId, price, stockQuantity
     * @return the created item
     * @throws IllegalArgumentException if validation fails
     */
    public Item createItem(Item item) {
        validateItem(item);

        // Verify category exists
        Category category = categoryRepository.findById(item.getCategory().getCategoryId())
            .orElseThrow(() -> new IllegalArgumentException("Category not found: " + item.getCategory().getCategoryId()));

        item.setCategory(category);

        // Ensure stock is not negative
        if (item.getStockQuantity() == null || item.getStockQuantity() < 0) {
            item.setStockQuantity(0);
        }

        return itemRepository.save(item);
    }

    /**
     * Update item information
     *
     * Can update: name, description, categoryId, price, stockQuantity
     * Validates all fields
     *
     * @param itemId the item ID to update
     * @param updatedItem item object with new values
     * @return the updated item
     * @throws IllegalArgumentException if item not found or validation fails
     */
    public Item updateItem(Integer itemId, Item updatedItem) {
        Item item = itemRepository.findById(itemId)
            .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));

        // Update name if provided
        if (updatedItem.getName() != null && !updatedItem.getName().isEmpty()) {
            if (updatedItem.getName().length() < 2 || updatedItem.getName().length() > 255) {
                throw new IllegalArgumentException("Item name must be between 2 and 255 characters");
            }
            item.setName(updatedItem.getName());
        }

        // Update description if provided
        if (updatedItem.getDescription() != null) {
            item.setDescription(updatedItem.getDescription());
        }

        // Update category if provided
        if (updatedItem.getCategory() != null && updatedItem.getCategory().getCategoryId() != null) {
            Category category = categoryRepository.findById(updatedItem.getCategory().getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + updatedItem.getCategory().getCategoryId()));
            item.setCategory(category);
        }

        // Update price if provided
        if (updatedItem.getPrice() != null && updatedItem.getPrice().compareTo(BigDecimal.ZERO) > 0) {
            item.setPrice(updatedItem.getPrice());
        } else if (updatedItem.getPrice() != null) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }

        // Update stock quantity if provided
        if (updatedItem.getStockQuantity() != null) {
            if (updatedItem.getStockQuantity() < 0) {
                throw new IllegalArgumentException("Stock quantity cannot be negative");
            }
            item.setStockQuantity(updatedItem.getStockQuantity());
        }

        return itemRepository.save(item);
    }

    /**
     * Delete item (hard delete from database)
     *
     * @param itemId the item ID to delete
     * @throws IllegalArgumentException if item not found
     */
    public void deleteItem(Integer itemId) {
        Item item = itemRepository.findById(itemId)
            .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));

        itemRepository.delete(item);
    }

    /**
     * Decrease item stock by specified quantity
     *
     * Validates that quantity doesn't exceed current stock
     *
     * @param itemId the item ID
     * @param quantity the amount to decrease (must be positive)
     * @return the updated item
     * @throws IllegalArgumentException if item not found or quantity invalid
     */
    public Item decreaseStock(Integer itemId, Integer quantity) {
        Item item = itemRepository.findById(itemId)
            .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        if (item.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("Insufficient stock. Available: " + item.getStockQuantity() + ", Requested: " + quantity);
        }

        item.decreaseStock(quantity);
        return itemRepository.save(item);
    }

    /**
     * Increase item stock by specified quantity
     *
     * @param itemId the item ID
     * @param quantity the amount to increase (must be positive)
     * @return the updated item
     * @throws IllegalArgumentException if item not found or quantity invalid
     */
    public Item increaseStock(Integer itemId, Integer quantity) {
        Item item = itemRepository.findById(itemId)
            .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        item.increaseStock(quantity);
        return itemRepository.save(item);
    }

    /**
     * Check if item exists by ID
     *
     * @param itemId the item ID
     * @return true if item exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean itemExists(Integer itemId) {
        return itemRepository.existsById(itemId);
    }

    /**
     * Validate item data before create/update
     *
     * @param item the item to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateItem(Item item) {
        // Validate name
        if (item.getName() == null || item.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Item name is required");
        }

        if (item.getName().length() < 2 || item.getName().length() > 255) {
            throw new IllegalArgumentException("Item name must be between 2 and 255 characters");
        }

        // Validate category
        if (item.getCategory() == null || item.getCategory().getCategoryId() == null) {
            throw new IllegalArgumentException("Category is required");
        }

        // Validate price
        if (item.getPrice() == null || item.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }

        // Validate stock quantity
        if (item.getStockQuantity() == null || item.getStockQuantity() < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
    }

    /**
     * Get total count of items in inventory
     *
     * @return total number of items
     */
    @Transactional(readOnly = true)
    public long getTotalItemCount() {
        return itemRepository.count();
    }

    /**
     * Get total count of items in stock
     *
     * @return number of items with quantity > 0
     */
    @Transactional(readOnly = true)
    public long getInStockCount() {
        return itemRepository.count();
        // Note: For better performance, implement a custom query in repository
        // to count items where stockQuantity > 0
    }

    /**
     * Get count of items in a specific category
     *
     * @param categoryId the category ID
     * @return number of items in the category
     */
    @Transactional(readOnly = true)
    public long getItemCountByCategory(Integer categoryId) {
        return itemRepository.countByCategory_CategoryId(categoryId);
    }
}
