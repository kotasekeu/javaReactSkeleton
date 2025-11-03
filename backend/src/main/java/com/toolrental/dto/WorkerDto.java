package com.toolrental.dto;

import com.toolrental.entity.AclRole;
import com.toolrental.entity.Worker;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class WorkerDto {
    
    private Long rowId;
    
    @NotBlank(message = "Worker ID is required")
    @Size(max = 36, message = "Worker ID must not exceed 36 characters")
    private String workerId;
    
    @NotNull(message = "Role is required")
    private RoleDto role;
    
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;
    
    @NotBlank(message = "Username is required")
    @Size(max = 100, message = "Username must not exceed 100 characters")
    private String username;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;
    
    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String phone;
    
    @Size(max = 255, message = "Street must not exceed 255 characters")
    private String street;
    
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;
    
    @Size(max = 20, message = "Postal code must not exceed 20 characters")
    private String postalCode;
    
    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean visible;
    
    // Password field for creation/update
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    public WorkerDto() {}

    public static WorkerDto fromEntity(Worker worker) {
        WorkerDto dto = new WorkerDto();
        dto.setRowId(worker.getRowId());
        dto.setWorkerId(worker.getWorkerId());
        dto.setFirstName(worker.getFirstName());
        dto.setLastName(worker.getLastName());
        dto.setUsername(worker.getUsername());
        dto.setEmail(worker.getEmail());
        dto.setPhone(worker.getPhone());
        dto.setStreet(worker.getStreet());
        dto.setCity(worker.getCity());
        dto.setPostalCode(worker.getPostalCode());
        dto.setCountry(worker.getCountry());
        dto.setCreatedAt(worker.getCreatedAt());
        dto.setUpdatedAt(worker.getUpdatedAt());
        dto.setVisible(worker.getVisible());
        
        if (worker.getRole() != null) {
            dto.setRole(RoleDto.fromEntity(worker.getRole()));
        }
        
        return dto;
    }

    public Worker toEntity() {
        Worker worker = new Worker();
        worker.setRowId(this.rowId);
        worker.setWorkerId(this.workerId);
        worker.setFirstName(this.firstName);
        worker.setLastName(this.lastName);
        worker.setUsername(this.username);
        worker.setEmail(this.email);
        worker.setPhone(this.phone);
        worker.setStreet(this.street);
        worker.setCity(this.city);
        worker.setPostalCode(this.postalCode);
        worker.setCountry(this.country);
        worker.setCreatedAt(this.createdAt);
        worker.setUpdatedAt(this.updatedAt);
        worker.setVisible(this.visible);
        
        if (this.role != null) {
            AclRole aclRole = new AclRole();
            aclRole.setRoleId(this.role.getRoleId());
            aclRole.setRoleName(this.role.getRoleName());
            worker.setRole(aclRole);
        }
        
        if (this.password != null && !this.password.trim().isEmpty()) {
            worker.setPasswordHash(this.password);
        }
        
        return worker;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Getters and setters
    public Long getRowId() { return rowId; }
    public void setRowId(Long rowId) { this.rowId = rowId; }

    public String getWorkerId() { return workerId; }
    public void setWorkerId(String workerId) { this.workerId = workerId; }

    public RoleDto getRole() { return role; }
    public void setRole(RoleDto role) { this.role = role; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Boolean getVisible() { return visible; }
    public void setVisible(Boolean visible) { this.visible = visible; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public static class RoleDto {
        private Integer roleId;
        private String roleName;
        private Integer parentRoleId;

        public RoleDto() {}

        public static RoleDto fromEntity(AclRole role) {
            RoleDto dto = new RoleDto();
            dto.setRoleId(role.getRoleId());
            dto.setRoleName(role.getRoleName());
            dto.setParentRoleId(role.getParentRoleId());
            return dto;
        }

        public Integer getRoleId() { return roleId; }
        public void setRoleId(Integer roleId) { this.roleId = roleId; }

        public String getRoleName() { return roleName; }
        public void setRoleName(String roleName) { this.roleName = roleName; }

        public Integer getParentRoleId() { return parentRoleId; }
        public void setParentRoleId(Integer parentRoleId) { this.parentRoleId = parentRoleId; }
    }
}