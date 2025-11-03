package com.toolrental.service;

import com.toolrental.entity.AclPrivilege;
import com.toolrental.entity.AclRole;
import com.toolrental.entity.AclResource;
import com.toolrental.repository.AclPrivilegeRepository;
import com.toolrental.repository.AclRoleRepository;
import com.toolrental.repository.AclResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AclPrivilegeService {

    private final AclPrivilegeRepository privilegeRepository;
    private final AclRoleRepository roleRepository;
    private final AclResourceRepository resourceRepository;

    @Autowired
    public AclPrivilegeService(AclPrivilegeRepository privilegeRepository, 
                              AclRoleRepository roleRepository,
                              AclResourceRepository resourceRepository) {
        this.privilegeRepository = privilegeRepository;
        this.roleRepository = roleRepository;
        this.resourceRepository = resourceRepository;
    }

    @Transactional(readOnly = true)
    public Page<AclPrivilege> findAll(Pageable pageable) {
        return privilegeRepository.findAllVisible(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<AclPrivilege> findById(Integer id) {
        return privilegeRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<AclPrivilege> findByRole(Integer roleId) {
        AclRole role = roleRepository.findById(roleId)
            .orElseThrow(() -> new RuntimeException("Role not found with id: " + roleId));
        return privilegeRepository.findByRoleAndVisible(role);
    }

    @Transactional(readOnly = true)
    public List<AclPrivilege> findByResource(Integer resourceId) {
        AclResource resource = resourceRepository.findById(resourceId)
            .orElseThrow(() -> new RuntimeException("Resource not found with id: " + resourceId));
        return privilegeRepository.findByResourceAndVisible(resource);
    }

    @Transactional(readOnly = true)
    public Page<AclPrivilege> search(String search, Pageable pageable) {
        return privilegeRepository.findBySearchAndVisible(search, pageable);
    }

    public AclPrivilege save(AclPrivilege privilege) {
        validatePrivilege(privilege);
        return privilegeRepository.save(privilege);
    }

    public AclPrivilege update(Integer id, AclPrivilege privilegeDetails) {
        AclPrivilege privilege = privilegeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Privilege not found with id: " + id));
        
        validatePrivilegeForUpdate(privilegeDetails, id);
        
        privilege.setPrivilegeId(privilegeDetails.getPrivilegeId());
        privilege.setRole(privilegeDetails.getRole());
        privilege.setResource(privilegeDetails.getResource());
        privilege.setAllowed(privilegeDetails.getAllowed());
        privilege.setVisible(privilegeDetails.getVisible());
        
        return privilegeRepository.save(privilege);
    }

    public void deleteById(Integer id) {
        AclPrivilege privilege = privilegeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Privilege not found with id: " + id));
        
        privilege.setVisible(false);
        privilegeRepository.save(privilege);
    }

    public void hardDeleteById(Integer id) {
        if (!privilegeRepository.existsById(id)) {
            throw new RuntimeException("Privilege not found with id: " + id);
        }
        privilegeRepository.deleteById(id);
    }

    private void validatePrivilege(AclPrivilege privilege) {
        if (privilege.getRole() == null) {
            throw new RuntimeException("Role is required");
        }
        
        if (privilege.getResource() == null) {
            throw new RuntimeException("Resource is required");
        }
        
        if (!roleRepository.existsById(privilege.getRole().getRoleId())) {
            throw new RuntimeException("Role not found with id: " + privilege.getRole().getRoleId());
        }
        
        if (!resourceRepository.existsById(privilege.getResource().getResourceId())) {
            throw new RuntimeException("Resource not found with id: " + privilege.getResource().getResourceId());
        }
        
        Optional<AclPrivilege> existingPrivilege = privilegeRepository.findByRoleAndResourceAndVisible(
            privilege.getRole(), privilege.getResource());
        if (existingPrivilege.isPresent()) {
            throw new RuntimeException("Privilege already exists for this role and resource combination");
        }
    }

    private void validatePrivilegeForUpdate(AclPrivilege privilegeDetails, Integer currentPrivilegeId) {
        if (privilegeDetails.getRole() == null) {
            throw new RuntimeException("Role is required");
        }
        
        if (privilegeDetails.getResource() == null) {
            throw new RuntimeException("Resource is required");
        }
        
        if (!roleRepository.existsById(privilegeDetails.getRole().getRoleId())) {
            throw new RuntimeException("Role not found with id: " + privilegeDetails.getRole().getRoleId());
        }
        
        if (!resourceRepository.existsById(privilegeDetails.getResource().getResourceId())) {
            throw new RuntimeException("Resource not found with id: " + privilegeDetails.getResource().getResourceId());
        }
        
        Optional<AclPrivilege> existingPrivilege = privilegeRepository.findByRoleAndResourceAndVisible(
            privilegeDetails.getRole(), privilegeDetails.getResource());
        if (existingPrivilege.isPresent() && !existingPrivilege.get().getRowId().equals(currentPrivilegeId)) {
            throw new RuntimeException("Privilege already exists for this role and resource combination");
        }
    }
}