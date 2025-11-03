package com.toolrental.service;

import com.toolrental.entity.ToolCategory;
import com.toolrental.repository.ToolCategoryRepository;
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
public class ToolCategoryService {
    
    private final ToolCategoryRepository categoryRepository;
    
    @Autowired
    public ToolCategoryService(ToolCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }
    
    // Find all categories
    public Page<ToolCategory> findAll(Pageable pageable) {
        return categoryRepository.findByVisibleOrderByName(true, pageable);
    }
    
    // Find root categories
    public Page<ToolCategory> findRootCategories(Pageable pageable) {
        return categoryRepository.findByVisibleAndParentCategoryIdIsNullOrderByName(true, pageable);
    }
    
    // Find child categories
    public Page<ToolCategory> findChildCategories(String parentCategoryId, Pageable pageable) {
        return categoryRepository.findByVisibleAndParentCategoryIdOrderByName(true, parentCategoryId, pageable);
    }
    
    // Search categories by name
    public Page<ToolCategory> searchByName(String searchTerm, Pageable pageable) {
        return categoryRepository.searchByName(true, searchTerm, pageable);
    }
    
    // Find by ID
    public Optional<ToolCategory> findById(Long id) {
        return categoryRepository.findById(id).filter(category -> category.getVisible());
    }
    
    // Find by category ID (business key)
    public Optional<ToolCategory> findByCategoryId(String categoryId) {
        return categoryRepository.findByCategoryIdAndVisible(categoryId, true);
    }
    
    // Find by name
    public Optional<ToolCategory> findByName(String name) {
        return categoryRepository.findByNameAndVisible(name, true);
    }
    
    // Save category
    public ToolCategory save(ToolCategory category) {
        if (category.getCategoryId() == null || category.getCategoryId().trim().isEmpty()) {
            category.setCategoryId(UUID.randomUUID().toString());
        }
        
        // Check for duplicate name
        if (existsByName(category.getName()) && 
            (category.getRowId() == null || 
             !categoryRepository.findByNameAndVisible(category.getName(), true)
                               .map(existing -> existing.getRowId().equals(category.getRowId()))
                               .orElse(false))) {
            throw new RuntimeException("Category with name '" + category.getName() + "' already exists");
        }
        
        return categoryRepository.save(category);
    }
    
    // Update category
    public ToolCategory update(Long id, ToolCategory categoryDetails) {
        ToolCategory category = findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        
        // Check for duplicate name
        if (!category.getName().equals(categoryDetails.getName()) &&
            existsByName(categoryDetails.getName())) {
            throw new RuntimeException("Category with name '" + categoryDetails.getName() + "' already exists");
        }
        
        category.setName(categoryDetails.getName());
        category.setParentCategoryId(categoryDetails.getParentCategoryId());
        
        return categoryRepository.save(category);
    }
    
    // Soft delete category
    public void deleteById(Long id) {
        ToolCategory category = findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        
        category.setVisible(false);
        categoryRepository.save(category);
    }
    
    // Hard delete category
    public void hardDeleteById(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Category not found with id: " + id);
        }
        categoryRepository.deleteById(id);
    }
    
    // Check if name exists
    public boolean existsByName(String name) {
        return categoryRepository.existsByNameAndVisible(name, true);
    }
    
    // Get all categories as list (for dropdowns)
    public List<ToolCategory> findAllAsList() {
        return categoryRepository.findByVisibleOrderByName(true);
    }
    
    // Get categories with tool count
    public Page<Object[]> findCategoriesWithToolCount(Pageable pageable) {
        return categoryRepository.findCategoriesWithToolCount(true, pageable);
    }
    
    // Get categories that have available tools (for customer view)
    public List<ToolCategory> findCategoriesWithAvailableTools() {
        return categoryRepository.findCategoriesWithAvailableTools();
    }
    
    // Admin-specific methods
    
    // Find all categories for admin
    public List<ToolCategory> findAllForAdmin() {
        return categoryRepository.findByVisibleOrderByName(true);
    }
    
    // Soft delete by category ID
    public boolean softDelete(String categoryId) {
        Optional<ToolCategory> categoryOpt = findByCategoryId(categoryId);
        if (categoryOpt.isPresent()) {
            ToolCategory category = categoryOpt.get();
            category.setVisible(false);
            categoryRepository.save(category);
            return true;
        }
        return false;
    }
}