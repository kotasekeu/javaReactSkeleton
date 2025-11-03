package com.toolrental.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tools")
public class Tool {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "row_id")
    private Long rowId;
    
    @NotBlank(message = "Tool ID is required")
    @Column(name = "tool_id", unique = true, nullable = false, length = 36)
    private String toolId;
    
    @NotBlank(message = "Tool name is required")
    @Size(max = 255, message = "Tool name must not exceed 255 characters")
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Size(max = 100, message = "Serial number must not exceed 100 characters")
    @Column(name = "serial_number", length = 100)
    private String serialNumber;
    
    @NotBlank(message = "Inventory number is required")
    @Size(max = 100, message = "Inventory number must not exceed 100 characters")
    @Column(name = "inventory_number", nullable = false, length = 100)
    private String inventoryNumber;
    
    @Size(max = 36, message = "Category ID must not exceed 36 characters")
    @Column(name = "category_id", length = 36)
    private String categoryId;
    
    @NotNull(message = "Price per day is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price per day must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Price per day must have at most 8 integer digits and 2 decimal places")
    @Column(name = "price_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerDay;
    
    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ToolStatus status = ToolStatus.available;
    
    @Column(name = "purchase_date")
    private LocalDate purchaseDate;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "visible", nullable = false)
    private Boolean visible = true;
    
    // Join with tool category
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", referencedColumnName = "category_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"tools", "childCategories", "parentCategory"})
    private ToolCategory category;
    
    public enum ToolStatus {
        available,
        rented,
        in_service,
        reserved,
        lost
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Constructors
    public Tool() {}
    
    public Tool(String toolId, String name, String description, String inventoryNumber, 
                String categoryId, BigDecimal pricePerDay) {
        this.toolId = toolId;
        this.name = name;
        this.description = description;
        this.inventoryNumber = inventoryNumber;
        this.categoryId = categoryId;
        this.pricePerDay = pricePerDay;
    }
    
    // Getters and Setters
    public Long getRowId() {
        return rowId;
    }
    
    public void setRowId(Long rowId) {
        this.rowId = rowId;
    }
    
    public String getToolId() {
        return toolId;
    }
    
    public void setToolId(String toolId) {
        this.toolId = toolId;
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
    
    public String getSerialNumber() {
        return serialNumber;
    }
    
    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }
    
    public String getInventoryNumber() {
        return inventoryNumber;
    }
    
    public void setInventoryNumber(String inventoryNumber) {
        this.inventoryNumber = inventoryNumber;
    }
    
    public String getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }
    
    public BigDecimal getPricePerDay() {
        return pricePerDay;
    }
    
    public void setPricePerDay(BigDecimal pricePerDay) {
        this.pricePerDay = pricePerDay;
    }
    
    public ToolStatus getStatus() {
        return status;
    }
    
    public void setStatus(ToolStatus status) {
        this.status = status;
    }
    
    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }
    
    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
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
    
    public Boolean getVisible() {
        return visible;
    }
    
    public void setVisible(Boolean visible) {
        this.visible = visible;
    }
    
    public ToolCategory getCategory() {
        return category;
    }
    
    public void setCategory(ToolCategory category) {
        this.category = category;
    }
}