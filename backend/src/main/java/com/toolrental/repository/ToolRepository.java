package com.toolrental.repository;

import com.toolrental.entity.Tool;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ToolRepository extends JpaRepository<Tool, Long> {
    
    // Find by toolId (business key)
    Optional<Tool> findByToolIdAndVisible(String toolId, Boolean visible);
    
    // Find all visible tools
    Page<Tool> findByVisibleOrderByCreatedAtDesc(Boolean visible, Pageable pageable);
    
    // Find available tools for customers
    Page<Tool> findByVisibleAndStatusOrderByCreatedAtDesc(Boolean visible, Tool.ToolStatus status, Pageable pageable);
    
    // Find by category
    Page<Tool> findByVisibleAndCategoryIdOrderByCreatedAtDesc(Boolean visible, String categoryId, Pageable pageable);
    
    // Find available tools by category
    Page<Tool> findByVisibleAndCategoryIdAndStatusOrderByCreatedAtDesc(
        Boolean visible, String categoryId, Tool.ToolStatus status, Pageable pageable);
    
    // Search tools by name or description
    @Query("SELECT t FROM Tool t WHERE t.visible = :visible AND " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.inventoryNumber) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY t.createdAt DESC")
    Page<Tool> searchTools(@Param("visible") Boolean visible, 
                           @Param("search") String search, 
                           Pageable pageable);
    
    // Search available tools for customers
    @Query("SELECT t FROM Tool t WHERE t.visible = :visible AND t.status = :status AND " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY t.createdAt DESC")
    Page<Tool> searchAvailableTools(@Param("visible") Boolean visible, 
                                   @Param("status") Tool.ToolStatus status,
                                   @Param("search") String search, 
                                   Pageable pageable);
    
    // Count tools by status
    long countByVisibleAndStatus(Boolean visible, Tool.ToolStatus status);
    
    // Find tools by status
    List<Tool> findByVisibleAndStatus(Boolean visible, Tool.ToolStatus status);
    
    // Check if tool exists by inventory number
    boolean existsByInventoryNumberAndVisible(String inventoryNumber, Boolean visible);
    
    // Find by inventory number
    Optional<Tool> findByInventoryNumberAndVisible(String inventoryNumber, Boolean visible);
    
    // Get distinct categories that have tools
    @Query("SELECT DISTINCT t.categoryId FROM Tool t WHERE t.visible = true AND t.categoryId IS NOT NULL")
    List<String> findDistinctCategoryIds();
    
    // Get tools with category information
    @Query("SELECT t FROM Tool t LEFT JOIN FETCH t.category WHERE t.visible = :visible ORDER BY t.createdAt DESC")
    Page<Tool> findAllWithCategory(@Param("visible") Boolean visible, Pageable pageable);
    
    // Get available tools with category information for customers
    @Query("SELECT t FROM Tool t LEFT JOIN FETCH t.category WHERE t.visible = :visible AND t.status = :status ORDER BY t.createdAt DESC")
    Page<Tool> findAvailableWithCategory(@Param("visible") Boolean visible, 
                                        @Param("status") Tool.ToolStatus status, 
                                        Pageable pageable);
}