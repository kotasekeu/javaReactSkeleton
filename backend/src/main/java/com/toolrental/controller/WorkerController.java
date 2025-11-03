package com.toolrental.controller;

import com.toolrental.entity.Worker;
import com.toolrental.service.WorkerService;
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
@RequestMapping("/api/admin/workers")
@CrossOrigin(origins = "*")
@Tag(name = "Workers", description = "Employee Management Operations")
public class WorkerController {

    private final WorkerService workerService;

    @Autowired
    public WorkerController(WorkerService workerService) {
        this.workerService = workerService;
    }

    @GetMapping
    public ResponseEntity<Page<Worker>> getAllWorkers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "rowId") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer roleId) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Worker> workers;
        if (roleId != null) {
            workers = workerService.findByRole(roleId, pageable);
        } else if (search != null && !search.trim().isEmpty()) {
            workers = workerService.search(search.trim(), pageable);
        } else {
            workers = workerService.findAll(pageable);
        }
        
        return ResponseEntity.ok(workers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Worker> getWorkerById(@PathVariable Long id) {
        return workerService.findById(id)
            .map(worker -> ResponseEntity.ok(worker))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/worker-id/{workerId}")
    public ResponseEntity<Worker> getWorkerByWorkerId(@PathVariable String workerId) {
        return workerService.findByWorkerId(workerId)
            .map(worker -> ResponseEntity.ok(worker))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<Worker> getWorkerByUsername(@PathVariable String username) {
        return workerService.findByUsername(username)
            .map(worker -> ResponseEntity.ok(worker))
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createWorker(@Valid @RequestBody Worker worker) {
        try {
            Worker savedWorker = workerService.save(worker);
            savedWorker.setPasswordHash(null); // Don't return password hash
            return ResponseEntity.status(HttpStatus.CREATED).body(savedWorker);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateWorker(@PathVariable Long id, @Valid @RequestBody Worker workerDetails) {
        try {
            Worker updatedWorker = workerService.update(id, workerDetails);
            updatedWorker.setPasswordHash(null); // Don't return password hash
            return ResponseEntity.ok(updatedWorker);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteWorker(@PathVariable Long id) {
        try {
            workerService.deleteById(id);
            return ResponseEntity.ok(new AclRoleController.SuccessResponse("Worker deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}/hard")
    public ResponseEntity<?> hardDeleteWorker(@PathVariable Long id) {
        try {
            workerService.hardDeleteById(id);
            return ResponseEntity.ok(new AclRoleController.SuccessResponse("Worker permanently deleted"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<?> changePassword(@PathVariable Long id, @RequestBody PasswordChangeRequest request) {
        try {
            workerService.changePassword(id, request.getNewPassword());
            return ResponseEntity.ok(new AclRoleController.SuccessResponse("Password changed successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AclRoleController.ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/exists/username/{username}")
    public ResponseEntity<Boolean> checkUsernameExists(@PathVariable String username) {
        boolean exists = workerService.existsByUsername(username);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/exists/email/{email}")
    public ResponseEntity<Boolean> checkEmailExists(@PathVariable String email) {
        boolean exists = workerService.existsByEmail(email);
        return ResponseEntity.ok(exists);
    }

    public static class PasswordChangeRequest {
        private String newPassword;
        
        public PasswordChangeRequest() {}
        
        public String getNewPassword() {
            return newPassword;
        }
        
        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
}