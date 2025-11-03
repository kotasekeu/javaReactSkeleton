package com.toolrental.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

@Entity
@Table(name = "acl_role")
public class AclRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Integer roleId;

    @NotBlank(message = "Role name is required")
    @Size(max = 100, message = "Role name must not exceed 100 characters")
    @Column(name = "role_name", nullable = false, unique = true)
    private String roleName;

    @Column(name = "parent_role_id")
    private Integer parentRoleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_role_id", insertable = false, updatable = false)
    private AclRole parentRole;

    @OneToMany(mappedBy = "parentRole", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<AclRole> childRoles;

    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<AclPrivilege> privileges;

    public AclRole() {}

    public AclRole(String roleName) {
        this.roleName = roleName;
    }

    public Integer getRoleId() {
        return roleId;
    }

    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public Integer getParentRoleId() {
        return parentRoleId;
    }

    public void setParentRoleId(Integer parentRoleId) {
        this.parentRoleId = parentRoleId;
    }

    public AclRole getParentRole() {
        return parentRole;
    }

    public void setParentRole(AclRole parentRole) {
        this.parentRole = parentRole;
    }

    public Set<AclRole> getChildRoles() {
        return childRoles;
    }

    public void setChildRoles(Set<AclRole> childRoles) {
        this.childRoles = childRoles;
    }

    public Set<AclPrivilege> getPrivileges() {
        return privileges;
    }

    public void setPrivileges(Set<AclPrivilege> privileges) {
        this.privileges = privileges;
    }
}