package com.toolrental.service;

import com.toolrental.entity.AclResource;
import com.toolrental.repository.AclResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
@Transactional
public class AclResourceService {

    private final AclResourceRepository resourceRepository;

    @Autowired
    public AclResourceService(AclResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    @Transactional(readOnly = true)
    public Page<AclResource> findAll(Pageable pageable) {
        return resourceRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<AclResource> findById(Integer id) {
        return resourceRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<AclResource> findByResourceName(String resourceName) {
        return resourceRepository.findByResourceName(resourceName);
    }

    @Transactional(readOnly = true)
    public Page<AclResource> search(String search, Pageable pageable) {
        return resourceRepository.findByResourceNameOrDescriptionContainingIgnoreCase(search, pageable);
    }

    public AclResource save(AclResource resource) {
        validateResource(resource);
        return resourceRepository.save(resource);
    }

    public AclResource update(Integer id, AclResource resourceDetails) {
        AclResource resource = resourceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Resource not found with id: " + id));
        
        validateResourceForUpdate(resourceDetails, id);
        
        resource.setResourceName(resourceDetails.getResourceName());
        resource.setDescription(resourceDetails.getDescription());
        
        return resourceRepository.save(resource);
    }

    public void deleteById(Integer id) {
        AclResource resource = resourceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Resource not found with id: " + id));
        
        if (resource.getPrivileges() != null && !resource.getPrivileges().isEmpty()) {
            throw new RuntimeException("Cannot delete resource with existing privileges. Please delete privileges first.");
        }
        
        resourceRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean existsByResourceName(String resourceName) {
        return resourceRepository.existsByResourceName(resourceName);
    }

    private void validateResource(AclResource resource) {
        if (resourceRepository.existsByResourceName(resource.getResourceName())) {
            throw new RuntimeException("Resource name already exists: " + resource.getResourceName());
        }
    }

    private void validateResourceForUpdate(AclResource resourceDetails, Integer currentResourceId) {
        Optional<AclResource> existingResource = resourceRepository.findByResourceName(resourceDetails.getResourceName());
        if (existingResource.isPresent() && !existingResource.get().getResourceId().equals(currentResourceId)) {
            throw new RuntimeException("Resource name already exists: " + resourceDetails.getResourceName());
        }
    }
}