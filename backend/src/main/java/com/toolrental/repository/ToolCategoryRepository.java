package com.toolrental.repository;

import com.toolrental.entity.ToolCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ToolCategoryRepository extends JpaRepository<ToolCategory, Long> {
    
    // Find by categoryId (business key)
    Optional<ToolCategory> findByCategoryIdAndVisible(String categoryId, Boolean visible);
    
    // Find all visible categories
    Page<ToolCategory> findByVisibleOrderByName(Boolean visible, Pageable pageable);
    
    // Find root categories (no parent)
    Page<ToolCategory> findByVisibleAndParentCategoryIdIsNullOrderByName(Boolean visible, Pageable pageable);
    
    // Find child categories
    Page<ToolCategory> findByVisibleAndParentCategoryIdOrderByName(Boolean visible, String parentCategoryId, Pageable pageable);
    
    // Search categories by name
    @Query("SELECT tc FROM ToolCategory tc WHERE tc.visible = :visible AND " +
           "LOWER(tc.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "ORDER BY tc.name")
    Page<ToolCategory> searchByName(@Param("visible") Boolean visible, 
                                   @Param("search") String search, 
                                   Pageable pageable);
    
    // Check if category name exists
    boolean existsByNameAndVisible(String name, Boolean visible);
    
    // Find by name
    Optional<ToolCategory> findByNameAndVisible(String name, Boolean visible);
    
    // Get all categories as list for dropdowns
    List<ToolCategory> findByVisibleOrderByName(Boolean visible);
    
    // Get categories with tools count
    @Query("SELECT tc, COUNT(t) as toolCount FROM ToolCategory tc " +
           "LEFT JOIN tc.tools t ON t.visible = true " +
           "WHERE tc.visible = :visible " +
           "GROUP BY tc.rowId " +
           "ORDER BY tc.name")
    Page<Object[]> findCategoriesWithToolCount(@Param("visible") Boolean visible, Pageable pageable);
    
    // Get categories that have available tools
    @Query("SELECT DISTINCT tc FROM ToolCategory tc " +
           "JOIN tc.tools t " +
           "WHERE tc.visible = true AND t.visible = true AND t.status = 'available' " +
           "ORDER BY tc.name")
    List<ToolCategory> findCategoriesWithAvailableTools();
}