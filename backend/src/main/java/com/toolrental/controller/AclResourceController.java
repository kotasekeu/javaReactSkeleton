package com.toolrental.controller;

import com.toolrental.entity.AclResource;
import com.toolrental.service.AclResourceService;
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
@RequestMapping("/api/admin/acl/resources")
@CrossOrigin(origins = "*")
public class AclResourceController {

    private final AclResourceService resourceService;

    @Autowired
    public AclResourceController(AclResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping
    public ResponseEntity<Page<AclResource>> getAllResources(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "resourceId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<AclResource> resources;
        if (search != null && !search.trim().isEmpty()) {
            resources = resourceService.search(search.trim(), pageable);
        } else {
            resources = resourceService.findAll(pageable);
        }
        
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AclResource> getResourceById(@PathVariable Integer id) {
        return resourceService.findById(id)
            .map(resource -> ResponseEntity.ok(resource))
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createResource(@Valid @RequestBody AclResource resource) {
        try {
            AclResource savedResource = resourceService.save(resource);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedResource);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateResource(@PathVariable Integer id, @Valid @RequestBody AclResource resourceDetails) {
        try {
            AclResource updatedResource = resourceService.update(id, resourceDetails);
            return ResponseEntity.ok(updatedResource);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteResource(@PathVariable Integer id) {
        try {
            resourceService.deleteById(id);
            return ResponseEntity.ok(new AclRoleController.SuccessResponse("Resource deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/exists/{resourceName}")
    public ResponseEntity<Boolean> checkResourceNameExists(@PathVariable String resourceName) {
        boolean exists = resourceService.existsByResourceName(resourceName);
        return ResponseEntity.ok(exists);
    }
}