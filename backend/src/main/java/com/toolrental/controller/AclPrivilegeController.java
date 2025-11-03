package com.toolrental.controller;

import com.toolrental.entity.AclPrivilege;
import com.toolrental.service.AclPrivilegeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/acl/privileges")
@CrossOrigin(origins = "*")
public class AclPrivilegeController {

    private final AclPrivilegeService privilegeService;

    @Autowired
    public AclPrivilegeController(AclPrivilegeService privilegeService) {
        this.privilegeService = privilegeService;
    }

    @GetMapping
    public ResponseEntity<Page<AclPrivilege>> getAllPrivileges(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "rowId") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String search) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<AclPrivilege> privileges;
        if (search != null && !search.trim().isEmpty()) {
            privileges = privilegeService.search(search.trim(), pageable);
        } else {
            privileges = privilegeService.findAll(pageable);
        }
        
        return ResponseEntity.ok(privileges);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AclPrivilege> getPrivilegeById(@PathVariable Integer id) {
        return privilegeService.findById(id)
            .map(privilege -> ResponseEntity.ok(privilege))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/role/{roleId}")
    public ResponseEntity<List<AclPrivilege>> getPrivilegesByRole(@PathVariable Integer roleId) {
        try {
            List<AclPrivilege> privileges = privilegeService.findByRole(roleId);
            return ResponseEntity.ok(privileges);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/resource/{resourceId}")
    public ResponseEntity<List<AclPrivilege>> getPrivilegesByResource(@PathVariable Integer resourceId) {
        try {
            List<AclPrivilege> privileges = privilegeService.findByResource(resourceId);
            return ResponseEntity.ok(privileges);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> createPrivilege(@Valid @RequestBody AclPrivilege privilege) {
        try {
            AclPrivilege savedPrivilege = privilegeService.save(privilege);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedPrivilege);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePrivilege(@PathVariable Integer id, @Valid @RequestBody AclPrivilege privilegeDetails) {
        try {
            AclPrivilege updatedPrivilege = privilegeService.update(id, privilegeDetails);
            return ResponseEntity.ok(updatedPrivilege);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePrivilege(@PathVariable Integer id) {
        try {
            privilegeService.deleteById(id);
            return ResponseEntity.ok(new AclRoleController.SuccessResponse("Privilege deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}/hard")
    public ResponseEntity<?> hardDeletePrivilege(@PathVariable Integer id) {
        try {
            privilegeService.hardDeleteById(id);
            return ResponseEntity.ok(new AclRoleController.SuccessResponse("Privilege permanently deleted"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }
}