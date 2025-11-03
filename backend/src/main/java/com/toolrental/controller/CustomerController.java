package com.toolrental.controller;

import com.toolrental.entity.Tool;
import com.toolrental.entity.ToolCategory;
import com.toolrental.service.ToolService;
import com.toolrental.service.ToolCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/customer/tools")
@CrossOrigin(origins = "*")
@Tag(name = "Customer - Tools", description = "Customer API for browsing available tools")
public class CustomerController {
    
    private final ToolService toolService;
    private final ToolCategoryService categoryService;
    
    @Autowired
    public CustomerController(ToolService toolService, ToolCategoryService categoryService) {
        this.toolService = toolService;
        this.categoryService = categoryService;
    }
    
    @GetMapping
    @Operation(summary = "Get available tools", description = "Retrieve paginated list of available tools for rent")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successful retrieval of tools",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "400", description = "Invalid parameters")
    })
    public ResponseEntity<Page<Tool>> getAvailableTools(
            @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "12") @RequestParam(defaultValue = "12") int size,
            @Parameter(description = "Sort field", example = "name") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction", example = "asc") @RequestParam(defaultValue = "desc") String sortDir,
            @Parameter(description = "Search term for tool name or description") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by category ID") @RequestParam(required = false) String categoryId) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Tool> tools;
        
        if (search != null && !search.trim().isEmpty()) {
            tools = toolService.searchAvailable(search.trim(), pageable);
        } else if (categoryId != null && !categoryId.trim().isEmpty()) {
            tools = toolService.findAvailableByCategory(categoryId.trim(), pageable);
        } else {
            tools = toolService.findAvailableWithCategory(pageable);
        }
        
        return ResponseEntity.ok(tools);
    }
    
    @GetMapping("/{toolId}")
    @Operation(summary = "Get tool details", description = "Retrieve detailed information about a specific tool")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tool found",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Tool.class))),
        @ApiResponse(responseCode = "404", description = "Tool not found")
    })
    public ResponseEntity<Tool> getToolById(
            @Parameter(description = "Tool ID", required = true) @PathVariable String toolId) {
        
        return toolService.findByToolId(toolId)
            .filter(tool -> tool.getStatus() == Tool.ToolStatus.available) // Only show available tools to customers
            .map(tool -> ResponseEntity.ok(tool))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/categories")
    @Operation(summary = "Get tool categories", description = "Retrieve all categories that have available tools")
    @ApiResponse(responseCode = "200", description = "Successful retrieval of categories")
    public ResponseEntity<List<ToolCategory>> getAvailableCategories() {
        List<ToolCategory> categories = categoryService.findCategoriesWithAvailableTools();
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/categories/{categoryId}")
    @Operation(summary = "Get category details", description = "Retrieve information about a specific category")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Category found",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ToolCategory.class))),
        @ApiResponse(responseCode = "404", description = "Category not found")
    })
    public ResponseEntity<ToolCategory> getCategoryById(
            @Parameter(description = "Category ID", required = true) @PathVariable String categoryId) {
        
        return categoryService.findByCategoryId(categoryId)
            .map(category -> ResponseEntity.ok(category))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/categories/{categoryId}/tools")
    @Operation(summary = "Get tools by category", description = "Retrieve available tools in a specific category")
    @ApiResponse(responseCode = "200", description = "Successful retrieval of tools in category")
    public ResponseEntity<Page<Tool>> getToolsByCategory(
            @Parameter(description = "Category ID", required = true) @PathVariable String categoryId,
            @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "12") @RequestParam(defaultValue = "12") int size,
            @Parameter(description = "Sort field", example = "name") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction", example = "asc") @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Tool> tools = toolService.findAvailableByCategory(categoryId, pageable);
        return ResponseEntity.ok(tools);
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search tools", description = "Search available tools by name or description")
    @ApiResponse(responseCode = "200", description = "Successful search results")
    public ResponseEntity<Page<Tool>> searchTools(
            @Parameter(description = "Search term", required = true) @RequestParam String q,
            @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "12") @RequestParam(defaultValue = "12") int size,
            @Parameter(description = "Sort field", example = "name") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction", example = "asc") @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Tool> tools = toolService.searchAvailable(q, pageable);
        return ResponseEntity.ok(tools);
    }
    
    @GetMapping("/featured")
    @Operation(summary = "Get featured tools", description = "Retrieve a selection of featured available tools")
    @ApiResponse(responseCode = "200", description = "Successful retrieval of featured tools")
    public ResponseEntity<Page<Tool>> getFeaturedTools(
            @Parameter(description = "Number of featured tools", example = "6") @RequestParam(defaultValue = "6") int limit) {
        
        // Get newest available tools as "featured"
        Pageable pageable = PageRequest.of(0, limit, Sort.by("createdAt").descending());
        Page<Tool> tools = toolService.findAvailableWithCategory(pageable);
        return ResponseEntity.ok(tools);
    }
}