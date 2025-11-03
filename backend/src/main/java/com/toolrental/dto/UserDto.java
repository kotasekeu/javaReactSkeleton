package com.toolrental.dto;

import com.toolrental.entity.User;
import java.time.LocalDateTime;

/**
 * UserDto - Data Transfer Object for User entity
 *
 * Used for API responses to avoid exposing sensitive password information.
 * Includes all user information except password hash.
 */
public class UserDto {
    private Integer userId;
    private String username;
    private String email;
    private User.UserType userType;
    private Integer active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Default constructor
     */
    public UserDto() {
    }

    /**
     * Constructor with all fields
     */
    public UserDto(Integer userId, String username, String email, User.UserType userType, Integer active, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.userType = userType;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Convert User entity to UserDto
     *
     * @param user the user entity
     * @return UserDto without password information
     */
    public static UserDto fromUser(User user) {
        return new UserDto(
            user.getUserId(),
            user.getUsername(),
            user.getEmail(),
            user.getUserType(),
            user.getActive(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }

    // Getters and Setters
    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public User.UserType getUserType() {
        return userType;
    }

    public void setUserType(User.UserType userType) {
        this.userType = userType;
    }

    public Integer getActive() {
        return active;
    }

    public void setActive(Integer active) {
        this.active = active;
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
}
