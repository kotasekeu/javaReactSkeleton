package com.toolrental.controller;

import com.toolrental.dto.ApiResponse;
import com.toolrental.dto.UserDto;
import com.toolrental.entity.User;
import com.toolrental.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController
 *
 * REST controller for authentication endpoints.
 * Handles user login and logout operations.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@Tag(name = "Authentication", description = "User authentication endpoints")
public class AuthController {

    private final UserService userService;

    /**
     * Constructor with dependency injection
     *
     * @param userService the user service
     */
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Login endpoint
     *
     * Authenticates user with username and password
     * Returns user information (without password) if successful
     *
     * @param loginRequest request containing username and password
     * @return ApiResponse with UserDto if authentication successful, 401 if failed
     */
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user with username and password")
    public ResponseEntity<ApiResponse<UserDto>> login(@RequestBody LoginRequest loginRequest) {
        try {
            // Validate input
            if (loginRequest.getUsername() == null || loginRequest.getUsername().isEmpty()) {
                return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Username is required"));
            }

            if (loginRequest.getPassword() == null || loginRequest.getPassword().isEmpty()) {
                return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Password is required"));
            }

            // Authenticate user
            User user = userService.authenticateUser(loginRequest.getUsername(), loginRequest.getPassword());
            UserDto userDto = UserDto.fromUser(user);

            return ResponseEntity.ok(ApiResponse.success("Login successful", userDto));

        } catch (IllegalArgumentException e) {
            // Invalid credentials
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Logout endpoint
     *
     * Simple logout endpoint (session-based logout)
     * In a stateless JWT-based system, logout is typically handled on the client side
     *
     * @return ApiResponse with success message
     */
    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Logout current user (optional for stateless systems)")
    public ResponseEntity<ApiResponse<String>> logout() {
        ApiResponse<String> response = ApiResponse.success("Logout successful");
        return ResponseEntity.ok(response);
    }

    /**
     * Login request DTO
     */
    public static class LoginRequest {
        private String username;
        private String password;

        public LoginRequest() {
        }

        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
