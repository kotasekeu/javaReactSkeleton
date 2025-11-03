package com.toolrental.service;

import com.toolrental.entity.User;
import com.toolrental.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * UserService
 *
 * Business logic layer for user management.
 * Handles CRUD operations, authentication, password management, and validation.
 *
 * All password-related operations use BCrypt hashing via PasswordEncoder.
 * All database operations are transactional for data consistency.
 *
 * Methods:
 * - CRUD: getAllUsers, getUserById, createUser, updateUser, deleteUser
 * - Authentication: authenticateUser, changePassword
 * - Search: getUserByUsername, getUserByEmail, searchUsers
 * - Validation: checkDuplicateUsername, checkDuplicateEmail
 */
@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor with dependency injection
     *
     * @param userRepository Spring Data JPA repository for User entity
     * @param passwordEncoder BCrypt password encoder for secure password hashing
     */
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Get all active users with pagination
     *
     * @param pageable pagination information (page, size, sort)
     * @return Page of active users
     */
    @Transactional(readOnly = true)
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findByActive(1, pageable);
    }

    /**
     * Get user by ID
     *
     * @param userId the user ID
     * @return Optional containing user if found
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserById(Integer userId) {
        return userRepository.findById(userId);
    }

    /**
     * Get user by username
     *
     * @param username the username to search for
     * @return Optional containing user if found
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Get user by email
     *
     * @param email the email to search for
     * @return Optional containing user if found
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Search users by username or email
     *
     * @param searchTerm search term for username or email
     * @param pageable pagination information
     * @return Page of users matching search criteria
     */
    @Transactional(readOnly = true)
    public Page<User> searchUsers(String searchTerm, Pageable pageable) {
        return userRepository.searchUsers(searchTerm, 1, pageable);
    }

    /**
     * Create a new user with password hashing
     *
     * Validates:
     * - Username length (3-255 characters)
     * - Email format and length
     * - Password length (6+ characters recommended)
     * - Username and email uniqueness
     *
     * @param user the user object with username, email, password, userType
     * @return the created user with hashed password
     * @throws IllegalArgumentException if validation fails
     */
    public User createUser(User user) {
        // Validate username
        if (user.getUsername() == null || user.getUsername().length() < 3 || user.getUsername().length() > 255) {
            throw new IllegalArgumentException("Username must be between 3 and 255 characters");
        }

        // Check for duplicate username
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + user.getUsername());
        }

        // Validate email
        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }

        // Check for duplicate email
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + user.getEmail());
        }

        // Validate password
        if (user.getPasswordHash() == null || user.getPasswordHash().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        // Hash password using BCrypt
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));

        // Set default values
        if (user.getUserType() == null) {
            user.setUserType(User.UserType.EDITOR);
        }
        if (user.getActive() == null) {
            user.setActive(1);
        }

        return userRepository.save(user);
    }

    /**
     * Update user information
     *
     * Can update: email, userType, active status
     * Does NOT update password (use changePassword instead)
     * Does NOT update username (immutable for data consistency)
     *
     * @param userId the user ID to update
     * @param updatedUser user object with new values
     * @return the updated user
     * @throws IllegalArgumentException if user not found or validation fails
     */
    public User updateUser(Integer userId, User updatedUser) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Update email if provided and different
        if (updatedUser.getEmail() != null && !updatedUser.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(updatedUser.getEmail())) {
                throw new IllegalArgumentException("Email already exists: " + updatedUser.getEmail());
            }
            user.setEmail(updatedUser.getEmail());
        }

        // Update user type if provided
        if (updatedUser.getUserType() != null) {
            user.setUserType(updatedUser.getUserType());
        }

        // Update active status if provided
        if (updatedUser.getActive() != null) {
            user.setActive(updatedUser.getActive());
        }

        return userRepository.save(user);
    }

    /**
     * Delete user (soft delete - sets active to 0)
     *
     * @param userId the user ID to delete
     * @throws IllegalArgumentException if user not found
     */
    public void deleteUser(Integer userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        user.setActive(0);
        userRepository.save(user);
    }

    /**
     * Authenticate user with username and password
     *
     * Validates password against BCrypt hash
     * Returns user if credentials match, throws exception otherwise
     *
     * @param username the username
     * @param password the plain text password
     * @return the authenticated user
     * @throws IllegalArgumentException if credentials are invalid
     */
    @Transactional(readOnly = true)
    public User authenticateUser(String username, String password) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        // Check if account is active
        if (user.getActive() == 0) {
            throw new IllegalArgumentException("Account is inactive");
        }

        // Verify password matches hash
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        return user;
    }

    /**
     * Change user password
     *
     * Validates old password before allowing change
     * Hashes new password before storing
     *
     * @param userId the user ID
     * @param oldPassword the current password (plain text)
     * @param newPassword the new password (plain text)
     * @throws IllegalArgumentException if user not found or old password incorrect
     */
    public void changePassword(Integer userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Verify old password
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        // Validate new password
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters");
        }

        // Hash and save new password
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * Check if username exists
     *
     * @param username the username to check
     * @return true if username exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Check if email exists
     *
     * @param email the email to check
     * @return true if email exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Get all users by role type
     *
     * @param userType the user type (ADMIN or EDITOR)
     * @param pageable pagination information
     * @return Page of users with specified role
     */
    @Transactional(readOnly = true)
    public Page<User> getUsersByRole(User.UserType userType, Pageable pageable) {
        return userRepository.findByUserTypeAndActive(userType, 1, pageable);
    }
}
