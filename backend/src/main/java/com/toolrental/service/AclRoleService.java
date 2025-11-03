package com.toolrental.service;

import com.toolrental.entity.AclRole;
import com.toolrental.repository.AclRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
@Transactional
public class AclRoleService {

    private final AclRoleRepository roleRepository;

    @Autowired
    public AclRoleService(AclRoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Transactional(readOnly = true)
    public Page<AclRole> findAll(Pageable pageable) {
        return roleRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<AclRole> findById(Integer id) {
        return roleRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<AclRole> findByRoleName(String roleName) {
        return roleRepository.findByRoleName(roleName);
    }

    @Transactional(readOnly = true)
    public Page<AclRole> searchByRoleName(String search, Pageable pageable) {
        return roleRepository.findByRoleNameContainingIgnoreCase(search, pageable);
    }

    @Transactional(readOnly = true)
    public Page<AclRole> findRootRoles(Pageable pageable) {
        return roleRepository.findRootRoles(pageable);
    }

    @Transactional(readOnly = true)
    public Page<AclRole> findByParentRoleId(Integer parentId, Pageable pageable) {
        return roleRepository.findByParentRoleId(parentId, pageable);
    }

    public AclRole save(AclRole role) {
        validateRole(role);
        return roleRepository.save(role);
    }

    public AclRole update(Integer id, AclRole roleDetails) {
        AclRole role = roleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Role not found with id: " + id));
        
        validateRoleForUpdate(roleDetails, id);
        
        role.setRoleName(roleDetails.getRoleName());
        role.setParentRoleId(roleDetails.getParentRoleId());
        
        return roleRepository.save(role);
    }

    public void deleteById(Integer id) {
        AclRole role = roleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Role not found with id: " + id));
        
        if (role.getChildRoles() != null && !role.getChildRoles().isEmpty()) {
            throw new RuntimeException("Cannot delete role with child roles. Please delete child roles first.");
        }
        
        roleRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean existsByRoleName(String roleName) {
        return roleRepository.existsByRoleName(roleName);
    }

    private void validateRole(AclRole role) {
        if (roleRepository.existsByRoleName(role.getRoleName())) {
            throw new RuntimeException("Role name already exists: " + role.getRoleName());
        }
        
        if (role.getParentRoleId() != null) {
            if (!roleRepository.existsById(role.getParentRoleId())) {
                throw new RuntimeException("Parent role not found with id: " + role.getParentRoleId());
            }
            
            if (wouldCreateCircularReference(role.getRoleId(), role.getParentRoleId())) {
                throw new RuntimeException("Circular reference detected. Role cannot be its own ancestor.");
            }
        }
    }

    private void validateRoleForUpdate(AclRole roleDetails, Integer currentRoleId) {
        Optional<AclRole> existingRole = roleRepository.findByRoleName(roleDetails.getRoleName());
        if (existingRole.isPresent() && !existingRole.get().getRoleId().equals(currentRoleId)) {
            throw new RuntimeException("Role name already exists: " + roleDetails.getRoleName());
        }
        
        if (roleDetails.getParentRoleId() != null) {
            if (roleDetails.getParentRoleId().equals(currentRoleId)) {
                throw new RuntimeException("Role cannot be its own parent");
            }
            
            if (!roleRepository.existsById(roleDetails.getParentRoleId())) {
                throw new RuntimeException("Parent role not found with id: " + roleDetails.getParentRoleId());
            }
            
            if (wouldCreateCircularReference(currentRoleId, roleDetails.getParentRoleId())) {
                throw new RuntimeException("Circular reference detected. Role cannot be its own ancestor.");
            }
        }
    }

    private boolean wouldCreateCircularReference(Integer roleId, Integer parentRoleId) {
        if (roleId == null || parentRoleId == null) {
            return false;
        }
        
        Integer currentParentId = parentRoleId;
        while (currentParentId != null) {
            if (currentParentId.equals(roleId)) {
                return true;
            }
            Optional<AclRole> parentRole = roleRepository.findById(currentParentId);
            currentParentId = parentRole.map(AclRole::getParentRoleId).orElse(null);
        }
        return false;
    }
}