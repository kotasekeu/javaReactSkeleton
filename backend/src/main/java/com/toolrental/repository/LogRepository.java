package com.toolrental.repository;

import com.toolrental.entity.Log;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * LogRepository
 *
 * Data access layer for Log entity.
 * Provides CRUD operations and custom queries for audit logging.
 *
 * Uses Spring Data JPA for database interactions.
 */
@Repository
public interface LogRepository extends JpaRepository<Log, Integer> {

    /**
     * Find all logs with pagination
     * @param pageable pagination information
     * @return Page of logs
     */
    Page<Log> findAll(Pageable pageable);

    /**
     * Find logs by action type with pagination
     * @param action the action type (CREATE, READ, UPDATE, DELETE)
     * @param pageable pagination information
     * @return Page of logs with the specified action
     */
    Page<Log> findByAction(String action, Pageable pageable);

    /**
     * Find logs by entity type with pagination
     * @param entityType the entity type (USER, CATEGORY, ITEM)
     * @param pageable pagination information
     * @return Page of logs for the specified entity type
     */
    Page<Log> findByEntityType(String entityType, Pageable pageable);

    /**
     * Find logs by user with pagination
     * @param userId the user ID
     * @param pageable pagination information
     * @return Page of logs created by the specified user
     */
    Page<Log> findByUser_UserId(Integer userId, Pageable pageable);

    /**
     * Find logs within a date range with pagination
     * @param startDate the start date
     * @param endDate the end date
     * @param pageable pagination information
     * @return Page of logs within the specified date range
     */
    Page<Log> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Find logs by entity ID with pagination
     * @param entityId the entity ID
     * @param pageable pagination information
     * @return Page of logs for the specified entity
     */
    Page<Log> findByEntityId(Integer entityId, Pageable pageable);

    /**
     * Find logs by action, entity type with pagination
     * @param action the action type
     * @param entityType the entity type
     * @param pageable pagination information
     * @return Page of logs matching criteria
     */
    Page<Log> findByActionAndEntityType(String action, String entityType, Pageable pageable);

    /**
     * Count logs by action type
     * @param action the action type
     * @return number of logs with the specified action
     */
    long countByAction(String action);

    /**
     * Count logs by entity type
     * @param entityType the entity type
     * @return number of logs for the specified entity type
     */
    long countByEntityType(String entityType);

    /**
     * Find recent logs for a specific entity
     * @param entityType the entity type
     * @param entityId the entity ID
     * @param limit the number of recent logs to retrieve
     * @return List of recent logs for the entity (most recent first)
     */
    @Query("SELECT l FROM Log l WHERE l.entityType = :entityType AND l.entityId = :entityId ORDER BY l.createdAt DESC")
    List<Log> findRecentLogsForEntity(@Param("entityType") String entityType, @Param("entityId") Integer entityId);

    /**
     * Get logs created after a specific timestamp
     * @param since the start timestamp
     * @param pageable pagination information
     * @return Page of logs created after the specified timestamp
     */
    Page<Log> findByCreatedAtAfter(LocalDateTime since, Pageable pageable);

    /**
     * Count logs created after a specific timestamp
     * @param since the start timestamp
     * @return number of logs created after the specified timestamp
     */
    long countByCreatedAtAfter(LocalDateTime since);
}