package com.toolrental.controller;

import com.toolrental.dto.ApiResponse;
import com.toolrental.dto.UserDto;
import com.toolrental.entity.User;
import com.toolrental.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

/**
 * UserController
 *
 * REST controller for user management endpoints.
 * Provides CRUD operations for users and password management.
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
@Tag(name = "Users", description = "User management endpoints")
public class UserController {

    private final UserService userService;

    /**
     * Constructor with dependency injection
     *
     * @param userService the user service
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Get all users with pagination
     *
     * @param page the page number (0-indexed)
     * @param size the page size
     * @return Page of UserDto objects
     */
    @GetMapping
    @Operation(summary = "Get all users", description = "Retrieve all active users with pagination")
    public ResponseEntity<Page<UserDto>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = userService.getAllUsers(pageable);

        // Convert to DTOs
        Page<UserDto> userDtos = new PageImpl<>(
            users.getContent().stream()
                .map(UserDto::fromUser)
                .collect(Collectors.toList()),
            pageable,
            users.getTotalElements()
        );

        return ResponseEntity.ok(userDtos);
    }

    /**
     * Search users by username or email
     *
     * @param search search term
     * @param page the page number
     * @param size the page size
     * @return Page of matching UserDto objects
     */
    @GetMapping("/search")
    @Operation(summary = "Search users", description = "Search users by username or email")
    public ResponseEntity<Page<UserDto>> searchUsers(
            @RequestParam String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = userService.searchUsers(search, pageable);

        // Convert to DTOs
        Page<UserDto> userDtos = new PageImpl<>(
            users.getContent().stream()
                .map(UserDto::fromUser)
                .collect(Collectors.toList()),
            pageable,
            users.getTotalElements()
        );

        return ResponseEntity.ok(userDtos);
    }

    /**
     * Get user by ID
     *
     * @param id the user ID
     * @return ApiResponse with UserDto if found
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieve a user by their ID")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable Integer id) {
        return userService.getUserById(id)
            .map(user -> ResponseEntity.ok(ApiResponse.success(UserDto.fromUser(user))))
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("User not found: " + id)));
    }

    /**
     * Create a new user (ADMIN only)
     *
     * @param user the user object with username, email, password, and userType
     * @return ApiResponse with created UserDto
     */
    @PostMapping
    @Operation(summary = "Create user", description = "Create a new user (ADMIN only)")
    public ResponseEntity<ApiResponse<UserDto>> createUser(@RequestBody User user) {
        try {
            User createdUser = userService.createUser(user);
            UserDto userDto = UserDto.fromUser(createdUser);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", userDto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Update user information (ADMIN only)
     *
     * @param id the user ID
     * @param updatedUser the updated user object
     * @return ApiResponse with updated UserDto
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update user", description = "Update user information (ADMIN only)")
    public ResponseEntity<ApiResponse<UserDto>> updateUser(
            @PathVariable Integer id,
            @RequestBody User updatedUser) {
        try {
            User user = userService.updateUser(id, updatedUser);
            UserDto userDto = UserDto.fromUser(user);
            return ResponseEntity.ok(ApiResponse.success("User updated successfully", userDto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Delete user (ADMIN only, soft delete)
     *
     * @param id the user ID
     * @param userType the user type from frontend (ADMIN or EDITOR)
     * @return ApiResponse with success message
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user", description = "Delete a user by ID (ADMIN only, soft delete)")
    public ResponseEntity<ApiResponse<String>> deleteUser(
            @PathVariable Integer id,
            @RequestHeader(value = "X-User-Type", required = false) String userType) {
        try {
            // Check if user is ADMIN
            if (userType == null || !userType.equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only ADMIN users can delete users"));
            }

            userService.deleteUser(id);
            return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Change user password
     *
     * @param id the user ID
     * @param request the change password request
     * @return ApiResponse with success message
     */
    @PostMapping("/{id}/change-password")
    @Operation(summary = "Change password", description = "Change user password (must provide old password)")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @PathVariable Integer id,
            @RequestBody ChangePasswordRequest request) {
        try {
            userService.changePassword(id, request.getOldPassword(), request.getNewPassword());
            return ResponseEntity.ok(ApiResponse.success("Password changed successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Change password request DTO
     */
    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;

        public ChangePasswordRequest() {
        }

        public ChangePasswordRequest(String oldPassword, String newPassword) {
            this.oldPassword = oldPassword;
            this.newPassword = newPassword;
        }

        public String getOldPassword() {
            return oldPassword;
        }

        public void setOldPassword(String oldPassword) {
            this.oldPassword = oldPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
}
