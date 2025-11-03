package com.toolrental.dto;

import com.toolrental.entity.Item;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ItemDto - Data Transfer Object for Item entity
 *
 * Used for API responses to provide item information with category details
 * and computed in-stock status.
 */
public class ItemDto {
    private Integer itemId;
    private Integer categoryId;
    private String categoryName;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stockQuantity;
    private Boolean inStock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Default constructor
     */
    public ItemDto() {
    }

    /**
     * Constructor with all fields
     */
    public ItemDto(Integer itemId, Integer categoryId, String categoryName, String name, String description, BigDecimal price, Integer stockQuantity, Boolean inStock, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.itemId = itemId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.inStock = inStock;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Convert Item entity to ItemDto
     *
     * Computes inStock status as (stockQuantity > 0)
     *
     * @param item the item entity
     * @return ItemDto with all fields populated
     */
    public static ItemDto fromItem(Item item) {
        Boolean inStock = item.getStockQuantity() != null && item.getStockQuantity() > 0;
        return new ItemDto(
            item.getItemId(),
            item.getCategory().getCategoryId(),
            item.getCategory().getName(),
            item.getName(),
            item.getDescription(),
            item.getPrice(),
            item.getStockQuantity(),
            inStock,
            item.getCreatedAt(),
            item.getUpdatedAt()
        );
    }

    // Getters and Setters
    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public Boolean getInStock() {
        return inStock;
    }

    public void setInStock(Boolean inStock) {
        this.inStock = inStock;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
