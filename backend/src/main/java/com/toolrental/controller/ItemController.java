package com.toolrental.controller;

import com.toolrental.dto.ApiResponse;
import com.toolrental.dto.ItemDto;
import com.toolrental.entity.Item;
import com.toolrental.service.ItemService;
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
 * ItemController
 *
 * REST controller for item management endpoints.
 * Provides CRUD operations for inventory items and stock management.
 */
@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = "*")
@Tag(name = "Items", description = "Inventory item management endpoints")
public class ItemController {

    private final ItemService itemService;

    /**
     * Constructor with dependency injection
     *
     * @param itemService the item service
     */
    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * Get all items with pagination
     *
     * @param page the page number (0-indexed)
     * @param size the page size
     * @return Page of ItemDto objects
     */
    @GetMapping
    @Operation(summary = "Get all items", description = "Retrieve all items with pagination")
    public ResponseEntity<Page<ItemDto>> getAllItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Item> items = itemService.getAllItems(pageable);

        // Convert to DTOs
        Page<ItemDto> itemDtos = new PageImpl<>(
            items.getContent().stream()
                .map(ItemDto::fromItem)
                .collect(Collectors.toList()),
            pageable,
            items.getTotalElements()
        );

        return ResponseEntity.ok(itemDtos);
    }

    /**
     * Get items that are in stock (quantity > 0)
     *
     * @param page the page number
     * @param size the page size
     * @return Page of in-stock ItemDto objects
     */
    @GetMapping("/in-stock")
    @Operation(summary = "Get items in stock", description = "Retrieve items with quantity greater than 0")
    public ResponseEntity<Page<ItemDto>> getItemsInStock(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Item> items = itemService.getItemsInStock(pageable);

        // Convert to DTOs
        Page<ItemDto> itemDtos = new PageImpl<>(
            items.getContent().stream()
                .map(ItemDto::fromItem)
                .collect(Collectors.toList()),
            pageable,
            items.getTotalElements()
        );

        return ResponseEntity.ok(itemDtos);
    }

    /**
     * Get items by category
     *
     * @param categoryId the category ID
     * @param page the page number
     * @param size the page size
     * @param inStockOnly whether to return only in-stock items (optional)
     * @return Page of ItemDto objects in the category
     */
    @GetMapping("/by-category/{categoryId}")
    @Operation(summary = "Get items by category", description = "Retrieve items in a specific category")
    public ResponseEntity<Page<ItemDto>> getItemsByCategory(
            @PathVariable Integer categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean inStockOnly) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Item> items;
        if (inStockOnly) {
            items = itemService.getItemsInStockByCategory(categoryId, pageable);
        } else {
            items = itemService.getItemsByCategory(categoryId, pageable);
        }

        // Convert to DTOs
        Page<ItemDto> itemDtos = new PageImpl<>(
            items.getContent().stream()
                .map(ItemDto::fromItem)
                .collect(Collectors.toList()),
            pageable,
            items.getTotalElements()
        );

        return ResponseEntity.ok(itemDtos);
    }

    /**
     * Search items by name or description
     *
     * @param search search term
     * @param categoryId optional category ID to filter by
     * @param page the page number
     * @param size the page size
     * @return Page of matching ItemDto objects
     */
    @GetMapping("/search")
    @Operation(summary = "Search items", description = "Search items by name or description")
    public ResponseEntity<Page<ItemDto>> searchItems(
            @RequestParam String search,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Item> items;
        if (categoryId != null) {
            items = itemService.searchItemsByCategory(search, categoryId, pageable);
        } else {
            items = itemService.searchItems(search, pageable);
        }

        // Convert to DTOs
        Page<ItemDto> itemDtos = new PageImpl<>(
            items.getContent().stream()
                .map(ItemDto::fromItem)
                .collect(Collectors.toList()),
            pageable,
            items.getTotalElements()
        );

        return ResponseEntity.ok(itemDtos);
    }

    /**
     * Get item by ID
     *
     * @param id the item ID
     * @return ApiResponse with ItemDto if found
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get item by ID", description = "Retrieve an item by its ID")
    public ResponseEntity<ApiResponse<ItemDto>> getItemById(@PathVariable Integer id) {
        return itemService.getItemById(id)
            .map(item -> ResponseEntity.ok(ApiResponse.success(ItemDto.fromItem(item))))
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Item not found: " + id)));
    }

    /**
     * Create a new item (ADMIN/EDITOR only)
     *
     * @param item the item object with name, categoryId, price, and stockQuantity
     * @return ApiResponse with created ItemDto
     */
    @PostMapping
    @Operation(summary = "Create item", description = "Create a new inventory item (ADMIN/EDITOR only)")
    public ResponseEntity<ApiResponse<ItemDto>> createItem(@RequestBody Item item) {
        try {
            Item createdItem = itemService.createItem(item);
            ItemDto itemDto = ItemDto.fromItem(createdItem);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Item created successfully", itemDto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Update item information (ADMIN/EDITOR only)
     *
     * @param id the item ID
     * @param updatedItem the updated item object
     * @return ApiResponse with updated ItemDto
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update item", description = "Update item information (ADMIN/EDITOR only)")
    public ResponseEntity<ApiResponse<ItemDto>> updateItem(
            @PathVariable Integer id,
            @RequestBody Item updatedItem) {
        try {
            Item item = itemService.updateItem(id, updatedItem);
            ItemDto itemDto = ItemDto.fromItem(item);
            return ResponseEntity.ok(ApiResponse.success("Item updated successfully", itemDto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Delete item (ADMIN only)
     *
     * @param id the item ID
     * @param userType the user type from frontend (ADMIN or EDITOR)
     * @return ApiResponse with success message
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete item", description = "Delete an item (ADMIN only)")
    public ResponseEntity<ApiResponse<String>> deleteItem(
            @PathVariable Integer id,
            @RequestHeader(value = "X-User-Type", required = false) String userType) {
        try {
            // Check if user is ADMIN
            if (userType == null || !userType.equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only ADMIN users can delete items"));
            }

            itemService.deleteItem(id);
            return ResponseEntity.ok(ApiResponse.success("Item deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Decrease item stock
     *
     * @param id the item ID
     * @param quantity the quantity to decrease
     * @return ApiResponse with updated ItemDto
     */
    @PostMapping("/{id}/stock/decrease")
    @Operation(summary = "Decrease stock", description = "Decrease item stock by specified quantity")
    public ResponseEntity<ApiResponse<ItemDto>> decreaseStock(
            @PathVariable Integer id,
            @RequestParam Integer quantity) {
        try {
            Item item = itemService.decreaseStock(id, quantity);
            ItemDto itemDto = ItemDto.fromItem(item);
            return ResponseEntity.ok(ApiResponse.success("Stock decreased successfully", itemDto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Increase item stock
     *
     * @param id the item ID
     * @param quantity the quantity to increase
     * @return ApiResponse with updated ItemDto
     */
    @PostMapping("/{id}/stock/increase")
    @Operation(summary = "Increase stock", description = "Increase item stock by specified quantity")
    public ResponseEntity<ApiResponse<ItemDto>> increaseStock(
            @PathVariable Integer id,
            @RequestParam Integer quantity) {
        try {
            Item item = itemService.increaseStock(id, quantity);
            ItemDto itemDto = ItemDto.fromItem(item);
            return ResponseEntity.ok(ApiResponse.success("Stock increased successfully", itemDto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}
