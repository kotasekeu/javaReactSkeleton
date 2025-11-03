package com.toolrental.controller;

import com.toolrental.entity.Tool;
import com.toolrental.entity.ToolCategory;
import com.toolrental.service.ToolService;
import com.toolrental.service.ToolCategoryService;
import com.toolrental.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
@Tag(name = "Admin - Management", description = "Admin API for managing tools, categories and system data")
public class AdminController {
    
    private final ToolService toolService;
    private final ToolCategoryService categoryService;
    
    @Autowired
    public AdminController(ToolService toolService, ToolCategoryService categoryService) {
        this.toolService = toolService;
        this.categoryService = categoryService;
    }
    
    // TOOLS CRUD OPERATIONS
    
    @GetMapping("/tools")
    @Operation(summary = "Get all tools", description = "Retrieve paginated list of all tools (including non-available)")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful retrieval of tools")
    public ResponseEntity<Page<Tool>> getAllTools(
            @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "12") @RequestParam(defaultValue = "12") int size,
            @Parameter(description = "Sort field", example = "name") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction", example = "asc") @RequestParam(defaultValue = "desc") String sortDir,
            @Parameter(description = "Search term for tool name or description") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by category ID") @RequestParam(required = false) String categoryId,
            @Parameter(description = "Filter by status") @RequestParam(required = false) String status) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Tool> tools = toolService.findAllForAdmin(pageable, search, categoryId, status);
        return ResponseEntity.ok(tools);
    }
    
    @GetMapping("/tools/{toolId}")
    @Operation(summary = "Get tool by ID", description = "Retrieve detailed information about a specific tool")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tool found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tool not found")
    })
    public ResponseEntity<ApiResponse<Tool>> getToolById(
            @Parameter(description = "Tool ID", required = true) @PathVariable String toolId) {
        
        Optional<Tool> tool = toolService.findByToolId(toolId);
        if (tool.isPresent()) {
            return ResponseEntity.ok(new ApiResponse<>(true, "Tool found", tool.get()));
        }
        
        return ResponseEntity.status(404)
            .body(new ApiResponse<>(false, "Tool not found", null));
    }
    
    @PostMapping("/tools")
    @Operation(summary = "Create new tool", description = "Create a new tool in the system")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Tool created successfully")
    public ResponseEntity<ApiResponse<Tool>> createTool(@Valid @RequestBody Tool tool) {
        try {
            Tool savedTool = toolService.save(tool);
            return ResponseEntity.status(201)
                .body(new ApiResponse<>(true, "Tool created successfully", savedTool));
        } catch (Exception e) {
            return ResponseEntity.status(400)
                .body(new ApiResponse<>(false, "Error creating tool: " + e.getMessage(), null));
        }
    }
    
    @PutMapping("/tools/{toolId}")
    @Operation(summary = "Update tool", description = "Update an existing tool")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tool updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tool not found")
    })
    public ResponseEntity<ApiResponse<Tool>> updateTool(
            @Parameter(description = "Tool ID", required = true) @PathVariable String toolId,
            @Valid @RequestBody Tool tool) {
        
        try {
            Optional<Tool> existingTool = toolService.findByToolId(toolId);
            if (existingTool.isPresent()) {
                tool.setToolId(toolId); // Ensure ID remains the same
                tool.setRowId(existingTool.get().getRowId()); // Keep the database ID
                Tool updatedTool = toolService.save(tool);
                return ResponseEntity.ok(new ApiResponse<>(true, "Tool updated successfully", updatedTool));
            }
            
            return ResponseEntity.status(404)
                .body(new ApiResponse<>(false, "Tool not found", null));
        } catch (Exception e) {
            return ResponseEntity.status(400)
                .body(new ApiResponse<>(false, "Error updating tool: " + e.getMessage(), null));
        }
    }
    
    @DeleteMapping("/tools/{toolId}")
    @Operation(summary = "Delete tool", description = "Soft delete a tool (set visible = false)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tool deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tool not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteTool(
            @Parameter(description = "Tool ID", required = true) @PathVariable String toolId) {
        
        try {
            boolean deleted = toolService.softDelete(toolId);
            if (deleted) {
                return ResponseEntity.ok(new ApiResponse<>(true, "Tool deleted successfully", null));
            }
            
            return ResponseEntity.status(404)
                .body(new ApiResponse<>(false, "Tool not found", null));
        } catch (Exception e) {
            return ResponseEntity.status(400)
                .body(new ApiResponse<>(false, "Error deleting tool: " + e.getMessage(), null));
        }
    }
    
    // CATEGORIES CRUD OPERATIONS
    
    @GetMapping("/categories")
    @Operation(summary = "Get all categories", description = "Retrieve all tool categories")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful retrieval of categories")
    public ResponseEntity<List<ToolCategory>> getAllCategories() {
        List<ToolCategory> categories = categoryService.findAllForAdmin();
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/categories/{categoryId}")
    @Operation(summary = "Get category by ID", description = "Retrieve detailed information about a specific category")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Category found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Category not found")
    })
    public ResponseEntity<ApiResponse<ToolCategory>> getCategoryById(
            @Parameter(description = "Category ID", required = true) @PathVariable String categoryId) {
        
        Optional<ToolCategory> category = categoryService.findByCategoryId(categoryId);
        if (category.isPresent()) {
            return ResponseEntity.ok(new ApiResponse<>(true, "Category found", category.get()));
        }
        
        return ResponseEntity.status(404)
            .body(new ApiResponse<>(false, "Category not found", null));
    }
    
    @PostMapping("/categories")
    @Operation(summary = "Create new category", description = "Create a new tool category")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Category created successfully")
    public ResponseEntity<ApiResponse<ToolCategory>> createCategory(@Valid @RequestBody ToolCategory category) {
        try {
            ToolCategory savedCategory = categoryService.save(category);
            return ResponseEntity.status(201)
                .body(new ApiResponse<>(true, "Category created successfully", savedCategory));
        } catch (Exception e) {
            return ResponseEntity.status(400)
                .body(new ApiResponse<>(false, "Error creating category: " + e.getMessage(), null));
        }
    }
    
    @PutMapping("/categories/{categoryId}")
    @Operation(summary = "Update category", description = "Update an existing tool category")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Category updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Category not found")
    })
    public ResponseEntity<ApiResponse<ToolCategory>> updateCategory(
            @Parameter(description = "Category ID", required = true) @PathVariable String categoryId,
            @Valid @RequestBody ToolCategory category) {
        
        try {
            Optional<ToolCategory> existingCategory = categoryService.findByCategoryId(categoryId);
            if (existingCategory.isPresent()) {
                category.setCategoryId(categoryId); // Ensure ID remains the same
                category.setRowId(existingCategory.get().getRowId()); // Keep the database ID
                ToolCategory updatedCategory = categoryService.save(category);
                return ResponseEntity.ok(new ApiResponse<>(true, "Category updated successfully", updatedCategory));
            }
            
            return ResponseEntity.status(404)
                .body(new ApiResponse<>(false, "Category not found", null));
        } catch (Exception e) {
            return ResponseEntity.status(400)
                .body(new ApiResponse<>(false, "Error updating category: " + e.getMessage(), null));
        }
    }
    
    @DeleteMapping("/categories/{categoryId}")
    @Operation(summary = "Delete category", description = "Soft delete a category (set visible = false)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Category deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Category not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @Parameter(description = "Category ID", required = true) @PathVariable String categoryId) {
        
        try {
            boolean deleted = categoryService.softDelete(categoryId);
            if (deleted) {
                return ResponseEntity.ok(new ApiResponse<>(true, "Category deleted successfully", null));
            }
            
            return ResponseEntity.status(404)
                .body(new ApiResponse<>(false, "Category not found", null));
        } catch (Exception e) {
            return ResponseEntity.status(400)
                .body(new ApiResponse<>(false, "Error deleting category: " + e.getMessage(), null));
        }
    }
    
    // TOOL STATUS MANAGEMENT
    
    @PutMapping("/tools/{toolId}/status")
    @Operation(summary = "Update tool status", description = "Update the status of a tool (available, rented, in_service, etc.)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tool status updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tool not found")
    })
    public ResponseEntity<ApiResponse<Tool>> updateToolStatus(
            @Parameter(description = "Tool ID", required = true) @PathVariable String toolId,
            @Parameter(description = "New status", required = true) @RequestParam String status) {
        
        try {
            Tool.ToolStatus newStatus = Tool.ToolStatus.valueOf(status);
            Optional<Tool> updatedTool = toolService.updateStatus(toolId, newStatus);
            
            if (updatedTool.isPresent()) {
                return ResponseEntity.ok(new ApiResponse<>(true, "Tool status updated successfully", updatedTool.get()));
            }
            
            return ResponseEntity.status(404)
                .body(new ApiResponse<>(false, "Tool not found", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400)
                .body(new ApiResponse<>(false, "Invalid status value", null));
        } catch (Exception e) {
            return ResponseEntity.status(400)
                .body(new ApiResponse<>(false, "Error updating tool status: " + e.getMessage(), null));
        }
    }
}