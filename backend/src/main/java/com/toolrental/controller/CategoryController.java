package com.toolrental.controller;

import com.toolrental.dto.ApiResponse;
import com.toolrental.dto.CategoryDto;
import com.toolrental.entity.Category;
import com.toolrental.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

/**
 * CategoryController
 *
 * REST controller for category management endpoints.
 * Provides CRUD operations for item categories.
 */
@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
@Tag(name = "Categories", description = "Item category management endpoints")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Constructor with dependency injection
     *
     * @param categoryService the category service
     */
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Get all categories with pagination
     *
     * @param page the page number (0-indexed)
     * @param size the page size
     * @return Page of CategoryDto objects
     */
    @GetMapping
    @Operation(summary = "Get all categories", description = "Retrieve all categories with pagination")
    public ResponseEntity<Page<CategoryDto>> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Category> categories = categoryService.getAllCategories(pageable);

        // Convert to DTOs with item count
        Page<CategoryDto> categoryDtos = new PageImpl<>(
            categories.getContent().stream()
                .map(cat -> CategoryDto.fromCategoryWithCount(cat, categoryService.getItemCount(cat.getCategoryId())))
                .collect(Collectors.toList()),
            pageable,
            categories.getTotalElements()
        );

        return ResponseEntity.ok(categoryDtos);
    }

    /**
     * Get all categories as a simple list (useful for dropdowns)
     *
     * @return ApiResponse with list of all CategoryDto objects
     */
    @GetMapping("/list")
    @Operation(summary = "Get categories list", description = "Retrieve all categories as a simple list (useful for dropdowns)")
    public ResponseEntity<ApiResponse<java.util.List<CategoryDto>>> getCategoriesList() {
        java.util.List<CategoryDto> categories = categoryService.getCategoriesList().stream()
            .map(CategoryDto::fromCategory)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    /**
     * Search categories by name or description
     *
     * @param search search term
     * @param page the page number
     * @param size the page size
     * @return Page of matching CategoryDto objects
     */
    @GetMapping("/search")
    @Operation(summary = "Search categories", description = "Search categories by name or description")
    public ResponseEntity<Page<CategoryDto>> searchCategories(
            @RequestParam String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Category> categories = categoryService.searchCategories(search, pageable);

        // Convert to DTOs
        Page<CategoryDto> categoryDtos = new PageImpl<>(
            categories.getContent().stream()
                .map(CategoryDto::fromCategory)
                .collect(Collectors.toList()),
            pageable,
            categories.getTotalElements()
        );

        return ResponseEntity.ok(categoryDtos);
    }

    /**
     * Get category by ID
     *
     * @param id the category ID
     * @return ApiResponse with CategoryDto if found
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID", description = "Retrieve a category by its ID")
    public ResponseEntity<ApiResponse<CategoryDto>> getCategoryById(@PathVariable Integer id) {
        return categoryService.getCategoryById(id)
            .map(category -> {
                CategoryDto dto = CategoryDto.fromCategoryWithCount(category, categoryService.getItemCount(id));
                return ResponseEntity.ok(ApiResponse.success(dto));
            })
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Category not found: " + id)));
    }

    /**
     * Create a new category (ADMIN/EDITOR only)
     *
     * @param category the category object with name and optional description
     * @return ApiResponse with created CategoryDto
     */
    @PostMapping
    @Operation(summary = "Create category", description = "Create a new category (ADMIN/EDITOR only)")
    public ResponseEntity<ApiResponse<CategoryDto>> createCategory(@RequestBody Category category) {
        try {
            Category createdCategory = categoryService.createCategory(category);
            CategoryDto categoryDto = CategoryDto.fromCategory(createdCategory);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created successfully", categoryDto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Update category information (ADMIN/EDITOR only)
     *
     * @param id the category ID
     * @param updatedCategory the updated category object
     * @return ApiResponse with updated CategoryDto
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update category", description = "Update category information (ADMIN/EDITOR only)")
    public ResponseEntity<ApiResponse<CategoryDto>> updateCategory(
            @PathVariable Integer id,
            @RequestBody Category updatedCategory) {
        try {
            Category category = categoryService.updateCategory(id, updatedCategory);
            CategoryDto categoryDto = CategoryDto.fromCategory(category);
            return ResponseEntity.ok(ApiResponse.success("Category updated successfully", categoryDto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Delete category (ADMIN only)
     *
     * Cannot delete if items exist in the category
     *
     * @param id the category ID
     * @param userType the user type from frontend (ADMIN or EDITOR)
     * @return ApiResponse with success message
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete category", description = "Delete a category (ADMIN only, cannot delete if items exist)")
    public ResponseEntity<ApiResponse<String>> deleteCategory(
            @PathVariable Integer id,
            @RequestHeader(value = "X-User-Type", required = false) String userType) {
        try {
            // Check if user is ADMIN
            if (userType == null || !userType.equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only ADMIN users can delete categories"));
            }

            categoryService.deleteCategory(id);
            return ResponseEntity.ok(ApiResponse.success("Category deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}
