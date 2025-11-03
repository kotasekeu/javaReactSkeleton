package com.toolrental.controller;

import com.toolrental.entity.AclRole;
import com.toolrental.service.AclRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/acl/roles")
@CrossOrigin(origins = "*")
@Tag(name = "ACL - Roles", description = "Access Control List - Role Management")
public class AclRoleController {

    private final AclRoleService roleService;

    @Autowired
    public AclRoleController(AclRoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping
    @Operation(summary = "Get all roles", description = "Retrieve a paginated list of all ACL roles with optional search")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successful retrieval of roles",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "400", description = "Invalid parameters")
    })
    public ResponseEntity<Page<AclRole>> getAllRoles(
            @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field", example = "roleId") @RequestParam(defaultValue = "roleId") String sortBy,
            @Parameter(description = "Sort direction", example = "asc") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Search term for role name") @RequestParam(required = false) String search) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<AclRole> roles;
        if (search != null && !search.trim().isEmpty()) {
            roles = roleService.searchByRoleName(search.trim(), pageable);
        } else {
            roles = roleService.findAll(pageable);
        }
        
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AclRole> getRoleById(@PathVariable Integer id) {
        return roleService.findById(id)
            .map(role -> ResponseEntity.ok(role))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/root")
    public ResponseEntity<Page<AclRole>> getRootRoles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("roleName").ascending());
        Page<AclRole> roles = roleService.findRootRoles(pageable);
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/children/{parentId}")
    public ResponseEntity<Page<AclRole>> getChildRoles(
            @PathVariable Integer parentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("roleName").ascending());
        Page<AclRole> roles = roleService.findByParentRoleId(parentId, pageable);
        return ResponseEntity.ok(roles);
    }

    @PostMapping
    @Operation(summary = "Create new role", description = "Create a new ACL role")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Role created successfully",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = AclRole.class))),
        @ApiResponse(responseCode = "400", description = "Invalid role data or role name already exists",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<?> createRole(
            @Parameter(description = "Role data to create", required = true) @Valid @RequestBody AclRole role) {
        try {
            AclRole savedRole = roleService.save(role);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedRole);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRole(@PathVariable Integer id, @Valid @RequestBody AclRole roleDetails) {
        try {
            AclRole updatedRole = roleService.update(id, roleDetails);
            return ResponseEntity.ok(updatedRole);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRole(@PathVariable Integer id) {
        try {
            roleService.deleteById(id);
            return ResponseEntity.ok(new SuccessResponse("Role deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/exists/{roleName}")
    public ResponseEntity<Boolean> checkRoleNameExists(@PathVariable String roleName) {
        boolean exists = roleService.existsByRoleName(roleName);
        return ResponseEntity.ok(exists);
    }

    public static class ErrorResponse {
        private String error;
        
        public ErrorResponse(String error) {
            this.error = error;
        }
        
        public String getError() {
            return error;
        }
        
        public void setError(String error) {
            this.error = error;
        }
    }

    public static class SuccessResponse {
        private String message;
        
        public SuccessResponse(String message) {
            this.message = message;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}