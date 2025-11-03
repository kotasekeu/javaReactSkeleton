package com.toolrental.service;

import com.toolrental.entity.Log;
import com.toolrental.entity.User;
import com.toolrental.repository.LogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * LogService
 *
 * Business logic layer for audit logging.
 * Provides read-only access to logs and helper methods to create log entries.
 *
 * All log creation operations are transactional and capture:
 * - User who performed the action
 * - Action type (CREATE, READ, UPDATE, DELETE)
 * - Entity type affected (USER, CATEGORY, ITEM)
 * - Entity ID that was affected
 * - Old and new values (for updates)
 * - IP address of the request
 * - Timestamp of the operation
 */
@Service
@Transactional
public class LogService {

    private final LogRepository logRepository;
    private final ObjectMapper objectMapper;

    /**
     * Constructor with dependency injection
     */
    public LogService(LogRepository logRepository) {
        this.logRepository = logRepository;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Get all logs with pagination
     */
    @Transactional(readOnly = true)
    public Page<Log> findAll(Pageable pageable) {
        return logRepository.findAll(pageable);
    }

    /**
     * Get log by ID
     */
    @Transactional(readOnly = true)
    public Optional<Log> findById(Integer id) {
        return logRepository.findById(id);
    }

    /**
     * Get logs by action type (CREATE, READ, UPDATE, DELETE)
     */
    @Transactional(readOnly = true)
    public Page<Log> findByAction(String action, Pageable pageable) {
        return logRepository.findByAction(action, pageable);
    }

    /**
     * Get logs by entity type (USER, CATEGORY, ITEM)
     */
    @Transactional(readOnly = true)
    public Page<Log> findByEntityType(String entityType, Pageable pageable) {
        return logRepository.findByEntityType(entityType, pageable);
    }

    /**
     * Get logs for a specific entity (by entityType and entityId)
     */
    @Transactional(readOnly = true)
    public Page<Log> findByEntity(String entityType, Integer entityId, Pageable pageable) {
        return logRepository.findByActionAndEntityType(entityType, entityId.toString(), pageable);
    }

    /**
     * Get logs by user (who performed the action)
     */
    @Transactional(readOnly = true)
    public Page<Log> findByUserId(Integer userId, Pageable pageable) {
        return logRepository.findByUser_UserId(userId, pageable);
    }

    /**
     * Get logs within a date range
     */
    @Transactional(readOnly = true)
    public Page<Log> findByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return logRepository.findByCreatedAtBetween(startDate, endDate, pageable);
    }

    /**
     * Get recent logs for a specific entity (most recent first)
     */
    @Transactional(readOnly = true)
    public List<Log> findRecentLogsForEntity(String entityType, Integer entityId) {
        return logRepository.findRecentLogsForEntity(entityType, entityId);
    }

    /**
     * Create a log entry
     */
    public Log createLog(Log log) {
        return logRepository.save(log);
    }

    /**
     * Log a user action with full details
     * Helper method to create log entries with all standard fields
     */
    public Log logUserAction(User user, String action, String entityType, Integer entityId) {
        Log log = new Log(user, action, entityType, entityId);
        return logRepository.save(log);
    }

    /**
     * Log a user action with old and new values (for updates)
     * Helper method to create log entries tracking changes
     */
    public Log logUserAction(User user, String action, String entityType, Integer entityId, String oldValue, String newValue) {
        Log log = new Log(user, action, entityType, entityId, oldValue, newValue);
        return logRepository.save(log);
    }

    /**
     * Log a creation action (CREATE action for new entity)
     */
    public Log logCreateAction(User user, String entityType, Integer entityId, String newValue) {
        Log log = new Log(user, "CREATE", entityType, entityId, null, newValue);
        return logRepository.save(log);
    }

    /**
     * Log an update action (UPDATE action for modified entity)
     */
    public Log logUpdateAction(User user, String entityType, Integer entityId, String oldValue, String newValue) {
        Log log = new Log(user, "UPDATE", entityType, entityId, oldValue, newValue);
        return logRepository.save(log);
    }

    /**
     * Log a deletion action (DELETE action for removed entity)
     */
    public Log logDeleteAction(User user, String entityType, Integer entityId, String oldValue) {
        Log log = new Log(user, "DELETE", entityType, entityId, oldValue, null);
        return logRepository.save(log);
    }

    /**
     * Get count of logs by action type
     */
    @Transactional(readOnly = true)
    public long getLogCountByAction(String action) {
        return logRepository.countByAction(action);
    }

    /**
     * Get count of logs by entity type
     */
    @Transactional(readOnly = true)
    public long getLogCountByEntityType(String entityType) {
        return logRepository.countByEntityType(entityType);
    }

    /**
     * Get logs created after a specific timestamp
     * Useful for monitoring recent activity
     */
    @Transactional(readOnly = true)
    public Page<Log> getRecentLogs(LocalDateTime since, Pageable pageable) {
        return logRepository.findByCreatedAtAfter(since, pageable);
    }

    /**
     * Get count of logs created after a specific timestamp
     * Useful for activity monitoring
     */
    @Transactional(readOnly = true)
    public long getRecentLogCount(LocalDateTime since) {
        return logRepository.countByCreatedAtAfter(since);
    }

    /**
     * Get total count of all logs
     */
    @Transactional(readOnly = true)
    public long getTotalLogCount() {
        return logRepository.count();
    }

    /**
     * Convert object to JSON string for logging
     * Helper method for storing object state in logs
     */
    public String objectToJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            return object.toString();
        }
    }

    /**
     * Get activity statistics
     * Returns counts of operations by type
     */
    @Transactional(readOnly = true)
    public String getActivitySummary() {
        long totalLogs = getTotalLogCount();
        long createCount = getLogCountByAction("CREATE");
        long updateCount = getLogCountByAction("UPDATE");
        long deleteCount = getLogCountByAction("DELETE");
        long readCount = getLogCountByAction("READ");

        return String.format(
            "Total Logs: %d | CREATE: %d | UPDATE: %d | DELETE: %d | READ: %d",
            totalLogs, createCount, updateCount, deleteCount, readCount
        );
    }
}