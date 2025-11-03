package com.toolrental.repository;

import com.toolrental.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UserRepository
 *
 * Data access layer for User entity.
 * Provides CRUD operations and custom queries for user management.
 *
 * Uses Spring Data JPA for database interactions.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    /**
     * Find user by username
     * @param username the username to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by email
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if user exists by username
     * @param username the username to check
     * @return true if user exists, false otherwise
     */
    boolean existsByUsername(String username);

    /**
     * Check if user exists by email
     * @param email the email to check
     * @return true if user exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Find active users by user type with pagination
     * @param userType the user type (ADMIN or EDITOR)
     * @param active the active status (1 or 0)
     * @param pageable pagination information
     * @return Page of users matching criteria
     */
    Page<User> findByUserTypeAndActive(User.UserType userType, Integer active, Pageable pageable);

    /**
     * Find active users with pagination
     * @param active the active status (1 or 0)
     * @param pageable pagination information
     * @return Page of active users
     */
    Page<User> findByActive(Integer active, Pageable pageable);

    /**
     * Search users by username or email (case-insensitive)
     * @param search search term for username or email
     * @param active the active status (1 or 0)
     * @param pageable pagination information
     * @return Page of users matching search criteria
     */
    @Query("SELECT u FROM User u WHERE u.active = :active AND (LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<User> searchUsers(@Param("search") String search, @Param("active") Integer active, Pageable pageable);
}
