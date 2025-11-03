package com.toolrental.service;

import com.toolrental.entity.Tool;
import com.toolrental.repository.ToolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class ToolService {
    
    private final ToolRepository toolRepository;
    
    @Autowired
    public ToolService(ToolRepository toolRepository) {
        this.toolRepository = toolRepository;
    }
    
    // Find all tools (admin)
    public Page<Tool> findAll(Pageable pageable) {
        return toolRepository.findByVisibleOrderByCreatedAtDesc(true, pageable);
    }
    
    // Find all available tools (customer)
    public Page<Tool> findAvailableTools(Pageable pageable) {
        return toolRepository.findByVisibleAndStatusOrderByCreatedAtDesc(true, Tool.ToolStatus.available, pageable);
    }
    
    // Find tools by category
    public Page<Tool> findByCategory(String categoryId, Pageable pageable) {
        return toolRepository.findByVisibleAndCategoryIdOrderByCreatedAtDesc(true, categoryId, pageable);
    }
    
    // Find available tools by category (customer)
    public Page<Tool> findAvailableByCategory(String categoryId, Pageable pageable) {
        return toolRepository.findByVisibleAndCategoryIdAndStatusOrderByCreatedAtDesc(
            true, categoryId, Tool.ToolStatus.available, pageable);
    }
    
    // Search tools
    public Page<Tool> search(String searchTerm, Pageable pageable) {
        return toolRepository.searchTools(true, searchTerm, pageable);
    }
    
    // Search available tools (customer)
    public Page<Tool> searchAvailable(String searchTerm, Pageable pageable) {
        return toolRepository.searchAvailableTools(true, Tool.ToolStatus.available, searchTerm, pageable);
    }
    
    // Find by ID
    public Optional<Tool> findById(Long id) {
        return toolRepository.findById(id).filter(tool -> tool.getVisible());
    }
    
    // Find by tool ID (business key)
    public Optional<Tool> findByToolId(String toolId) {
        return toolRepository.findByToolIdAndVisible(toolId, true);
    }
    
    // Find by inventory number
    public Optional<Tool> findByInventoryNumber(String inventoryNumber) {
        return toolRepository.findByInventoryNumberAndVisible(inventoryNumber, true);
    }
    
    // Save tool
    public Tool save(Tool tool) {
        if (tool.getToolId() == null || tool.getToolId().trim().isEmpty()) {
            tool.setToolId(UUID.randomUUID().toString());
        }
        
        // Check for duplicate inventory number
        if (existsByInventoryNumber(tool.getInventoryNumber()) && 
            (tool.getRowId() == null || 
             !toolRepository.findByInventoryNumberAndVisible(tool.getInventoryNumber(), true)
                           .map(existing -> existing.getRowId().equals(tool.getRowId()))
                           .orElse(false))) {
            throw new RuntimeException("Tool with inventory number '" + tool.getInventoryNumber() + "' already exists");
        }
        
        return toolRepository.save(tool);
    }
    
    // Update tool
    public Tool update(Long id, Tool toolDetails) {
        Tool tool = findById(id)
            .orElseThrow(() -> new RuntimeException("Tool not found with id: " + id));
        
        // Check for duplicate inventory number
        if (!tool.getInventoryNumber().equals(toolDetails.getInventoryNumber()) &&
            existsByInventoryNumber(toolDetails.getInventoryNumber())) {
            throw new RuntimeException("Tool with inventory number '" + toolDetails.getInventoryNumber() + "' already exists");
        }
        
        tool.setName(toolDetails.getName());
        tool.setDescription(toolDetails.getDescription());
        tool.setSerialNumber(toolDetails.getSerialNumber());
        tool.setInventoryNumber(toolDetails.getInventoryNumber());
        tool.setCategoryId(toolDetails.getCategoryId());
        tool.setPricePerDay(toolDetails.getPricePerDay());
        tool.setStatus(toolDetails.getStatus());
        tool.setPurchaseDate(toolDetails.getPurchaseDate());
        
        return toolRepository.save(tool);
    }
    
    // Soft delete tool
    public void deleteById(Long id) {
        Tool tool = findById(id)
            .orElseThrow(() -> new RuntimeException("Tool not found with id: " + id));
        
        tool.setVisible(false);
        toolRepository.save(tool);
    }
    
    // Hard delete tool
    public void hardDeleteById(Long id) {
        if (!toolRepository.existsById(id)) {
            throw new RuntimeException("Tool not found with id: " + id);
        }
        toolRepository.deleteById(id);
    }
    
    // Check if inventory number exists
    public boolean existsByInventoryNumber(String inventoryNumber) {
        return toolRepository.existsByInventoryNumberAndVisible(inventoryNumber, true);
    }
    
    // Count tools by status
    public long countByStatus(Tool.ToolStatus status) {
        return toolRepository.countByVisibleAndStatus(true, status);
    }
    
    // Find tools by status
    public List<Tool> findByStatus(Tool.ToolStatus status) {
        return toolRepository.findByVisibleAndStatus(true, status);
    }
    
    // Get distinct category IDs that have tools
    public List<String> getDistinctCategoryIds() {
        return toolRepository.findDistinctCategoryIds();
    }
    
    // Find all tools with category information
    public Page<Tool> findAllWithCategory(Pageable pageable) {
        return toolRepository.findAllWithCategory(true, pageable);
    }
    
    // Find available tools with category information (customer)
    public Page<Tool> findAvailableWithCategory(Pageable pageable) {
        return toolRepository.findAvailableWithCategory(true, Tool.ToolStatus.available, pageable);
    }
    
    // Update tool status
    public Tool updateStatus(Long id, Tool.ToolStatus status) {
        Tool tool = findById(id)
            .orElseThrow(() -> new RuntimeException("Tool not found with id: " + id));
        
        tool.setStatus(status);
        return toolRepository.save(tool);
    }
    
    // Mark tool as rented
    public Tool markAsRented(Long id) {
        return updateStatus(id, Tool.ToolStatus.rented);
    }
    
    // Mark tool as available
    public Tool markAsAvailable(Long id) {
        return updateStatus(id, Tool.ToolStatus.available);
    }
    
    // Mark tool as in service
    public Tool markAsInService(Long id) {
        return updateStatus(id, Tool.ToolStatus.in_service);
    }
    
    // Admin-specific methods
    
    // Find all tools for admin (including all statuses)
    public Page<Tool> findAllForAdmin(Pageable pageable, String search, String categoryId, String status) {
        if (search != null && !search.trim().isEmpty()) {
            return searchAllForAdmin(search.trim(), pageable);
        } else if (categoryId != null && !categoryId.trim().isEmpty()) {
            return findByCategoryForAdmin(categoryId.trim(), pageable);
        } else if (status != null && !status.trim().isEmpty()) {
            try {
                Tool.ToolStatus toolStatus = Tool.ToolStatus.valueOf(status.trim());
                return toolRepository.findByVisibleAndStatusOrderByCreatedAtDesc(true, toolStatus, pageable);
            } catch (IllegalArgumentException e) {
                return toolRepository.findByVisibleOrderByCreatedAtDesc(true, pageable);
            }
        } else {
            return findAllWithCategory(pageable);
        }
    }
    
    // Search all tools for admin (including non-available)
    public Page<Tool> searchAllForAdmin(String searchTerm, Pageable pageable) {
        return toolRepository.searchTools(true, searchTerm, pageable);
    }
    
    // Find tools by category for admin (including non-available)
    public Page<Tool> findByCategoryForAdmin(String categoryId, Pageable pageable) {
        return toolRepository.findByVisibleAndCategoryIdOrderByCreatedAtDesc(true, categoryId, pageable);
    }
    
    // Soft delete by tool ID
    public boolean softDelete(String toolId) {
        Optional<Tool> toolOpt = findByToolId(toolId);
        if (toolOpt.isPresent()) {
            Tool tool = toolOpt.get();
            tool.setVisible(false);
            toolRepository.save(tool);
            return true;
        }
        return false;
    }
    
    // Update status by tool ID
    public Optional<Tool> updateStatus(String toolId, Tool.ToolStatus status) {
        Optional<Tool> toolOpt = findByToolId(toolId);
        if (toolOpt.isPresent()) {
            Tool tool = toolOpt.get();
            tool.setStatus(status);
            Tool savedTool = toolRepository.save(tool);
            return Optional.of(savedTool);
        }
        return Optional.empty();
    }
}