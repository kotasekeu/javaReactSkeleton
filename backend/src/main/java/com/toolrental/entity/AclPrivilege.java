package com.toolrental.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "acl_privilege")
public class AclPrivilege {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "row_id")
    private Integer rowId;

    @NotNull(message = "Privilege ID is required")
    @Column(name = "privilege_id", nullable = false)
    private Integer privilegeId;

    @NotNull(message = "Role is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private AclRole role;

    @NotNull(message = "Resource is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resource_id", nullable = false)
    private AclResource resource;

    @Enumerated(EnumType.STRING)
    @Column(name = "allowed", nullable = false)
    private PermissionType allowed = PermissionType.ALLOW;

    @Column(name = "visible", nullable = false)
    private Boolean visible = true;

    @Column(name = "added", nullable = false)
    private LocalDateTime added = LocalDateTime.now();

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    public enum PermissionType {
        ALLOW("allow"),
        DENY("deny");

        private final String value;

        PermissionType(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    public AclPrivilege() {}

    public AclPrivilege(Integer privilegeId, AclRole role, AclResource resource, PermissionType allowed) {
        this.privilegeId = privilegeId;
        this.role = role;
        this.resource = resource;
        this.allowed = allowed;
    }

    @PreUpdate
    public void preUpdate() {
        this.timestamp = LocalDateTime.now();
    }

    public Integer getRowId() {
        return rowId;
    }

    public void setRowId(Integer rowId) {
        this.rowId = rowId;
    }

    public Integer getPrivilegeId() {
        return privilegeId;
    }

    public void setPrivilegeId(Integer privilegeId) {
        this.privilegeId = privilegeId;
    }

    public AclRole getRole() {
        return role;
    }

    public void setRole(AclRole role) {
        this.role = role;
    }

    public AclResource getResource() {
        return resource;
    }

    public void setResource(AclResource resource) {
        this.resource = resource;
    }

    public PermissionType getAllowed() {
        return allowed;
    }

    public void setAllowed(PermissionType allowed) {
        this.allowed = allowed;
    }

    public Boolean getVisible() {
        return visible;
    }

    public void setVisible(Boolean visible) {
        this.visible = visible;
    }

    public LocalDateTime getAdded() {
        return added;
    }

    public void setAdded(LocalDateTime added) {
        this.added = added;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}