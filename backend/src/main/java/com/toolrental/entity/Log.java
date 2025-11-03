package com.toolrental.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Log Entity
 *
 * Represents an audit log entry for all operations in the AssetSphere system.
 * Used for tracking changes, user actions, and system events.
 *
 * This entity is mapped to the 'logs' table in the database.
 *
 * Fields:
 *  - logId: Primary key (auto-incremented)
 *  - userId: Foreign key to User who performed the action (nullable)
 *  - action: Type of action (CREATE, READ, UPDATE, DELETE)
 *  - entityType: Type of entity affected (USER, CATEGORY, ITEM)
 *  - entityId: ID of the affected entity
 *  - oldValue: JSON representation of previous value (for updates)
 *  - newValue: JSON representation of new value
 *  - ipAddress: IP address of the request
 *  - createdAt: Timestamp when log was created
 */
@Entity
@Table(name = "logs", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_action", columnList = "action"),
    @Index(name = "idx_entity_type", columnList = "entity_type"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
public class Log {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Integer logId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    @Column(name = "action", nullable = false)
    private String action; // CREATE, READ, UPDATE, DELETE

    @Column(name = "entity_type", nullable = false)
    private String entityType; // USER, CATEGORY, ITEM

    @Column(name = "entity_id")
    private Integer entityId;

    @Column(name = "old_value", columnDefinition = "JSON")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "JSON")
    private String newValue;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Log() {}

    public Log(User user, String action, String entityType, Integer entityId) {
        this.user = user;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
    }

    public Log(User user, String action, String entityType, Integer entityId, String oldValue, String newValue) {
        this.user = user;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    // ========== Lifecycle Methods ==========

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // ========== Getters and Setters ==========

    public Integer getLogId() {
        return logId;
    }

    public void setLogId(Integer logId) {
        this.logId = logId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public Integer getEntityId() {
        return entityId;
    }

    public void setEntityId(Integer entityId) {
        this.entityId = entityId;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // ========== Enums for Constants ==========

    public enum Action {
        CREATE, READ, UPDATE, DELETE
    }

    public enum EntityType {
        USER, CATEGORY, ITEM
    }
}