package com.toolrental.dto;

import com.toolrental.entity.Category;
import java.time.LocalDateTime;

/**
 * CategoryDto - Data Transfer Object for Category entity
 *
 * Used for API responses to provide category information with optional item count.
 */
public class CategoryDto {
    private Integer categoryId;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long itemCount;

    /**
     * Default constructor
     */
    public CategoryDto() {
    }

    /**
     * Constructor without item count
     */
    public CategoryDto(Integer categoryId, String name, String description, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Constructor with all fields including item count
     */
    public CategoryDto(Integer categoryId, String name, String description, LocalDateTime createdAt, LocalDateTime updatedAt, Long itemCount) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.itemCount = itemCount;
    }

    /**
     * Convert Category entity to CategoryDto
     *
     * @param category the category entity
     * @return CategoryDto without item count
     */
    public static CategoryDto fromCategory(Category category) {
        return new CategoryDto(
            category.getCategoryId(),
            category.getName(),
            category.getDescription(),
            category.getCreatedAt(),
            category.getUpdatedAt()
        );
    }

    /**
     * Convert Category entity to CategoryDto with item count
     *
     * @param category the category entity
     * @param itemCount the number of items in this category
     * @return CategoryDto with item count
     */
    public static CategoryDto fromCategoryWithCount(Category category, Long itemCount) {
        return new CategoryDto(
            category.getCategoryId(),
            category.getName(),
            category.getDescription(),
            category.getCreatedAt(),
            category.getUpdatedAt(),
            itemCount
        );
    }

    // Getters and Setters
    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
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

    public Long getItemCount() {
        return itemCount;
    }

    public void setItemCount(Long itemCount) {
        this.itemCount = itemCount;
    }
}
