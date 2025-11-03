package com.toolrental.service;

import com.toolrental.entity.Worker;
import com.toolrental.entity.AclRole;
import com.toolrental.repository.WorkerRepository;
import com.toolrental.repository.AclRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class WorkerService {

    private final WorkerRepository workerRepository;
    private final AclRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public WorkerService(WorkerRepository workerRepository, 
                        AclRoleRepository roleRepository,
                        PasswordEncoder passwordEncoder) {
        this.workerRepository = workerRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Page<Worker> findAll(Pageable pageable) {
        return workerRepository.findAllVisible(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Worker> findById(Long id) {
        return workerRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Worker> findByWorkerId(String workerId) {
        return workerRepository.findByWorkerIdAndVisible(workerId);
    }

    @Transactional(readOnly = true)
    public Optional<Worker> findByUsername(String username) {
        return workerRepository.findByUsernameAndVisible(username);
    }

    @Transactional(readOnly = true)
    public Page<Worker> search(String search, Pageable pageable) {
        return workerRepository.findBySearchAndVisible(search, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Worker> findByRole(Integer roleId, Pageable pageable) {
        return workerRepository.findByRoleIdAndVisible(roleId, pageable);
    }

    public Worker save(Worker worker) {
        validateWorker(worker);
        
        if (worker.getWorkerId() == null || worker.getWorkerId().isEmpty()) {
            worker.setWorkerId(UUID.randomUUID().toString());
        }
        
        if (worker.getPasswordHash() != null && !worker.getPasswordHash().isEmpty()) {
            worker.setPasswordHash(passwordEncoder.encode(worker.getPasswordHash()));
        }
        
        return workerRepository.save(worker);
    }

    public Worker update(Long id, Worker workerDetails) {
        Worker worker = workerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Worker not found with id: " + id));
        
        validateWorkerForUpdate(workerDetails, id);
        
        worker.setFirstName(workerDetails.getFirstName());
        worker.setLastName(workerDetails.getLastName());
        worker.setUsername(workerDetails.getUsername());
        worker.setEmail(workerDetails.getEmail());
        worker.setPhone(workerDetails.getPhone());
        worker.setStreet(workerDetails.getStreet());
        worker.setCity(workerDetails.getCity());
        worker.setPostalCode(workerDetails.getPostalCode());
        worker.setCountry(workerDetails.getCountry());
        worker.setRole(workerDetails.getRole());
        
        if (workerDetails.getPasswordHash() != null && !workerDetails.getPasswordHash().isEmpty()) {
            worker.setPasswordHash(passwordEncoder.encode(workerDetails.getPasswordHash()));
        }
        
        return workerRepository.save(worker);
    }

    public void deleteById(Long id) {
        Worker worker = workerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Worker not found with id: " + id));
        
        worker.setVisible(false);
        workerRepository.save(worker);
    }

    public void hardDeleteById(Long id) {
        if (!workerRepository.existsById(id)) {
            throw new RuntimeException("Worker not found with id: " + id);
        }
        workerRepository.deleteById(id);
    }

    public Worker changePassword(Long id, String newPassword) {
        Worker worker = workerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Worker not found with id: " + id));
        
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new RuntimeException("New password cannot be empty");
        }
        
        if (newPassword.length() < 6) {
            throw new RuntimeException("Password must be at least 6 characters long");
        }
        
        worker.setPasswordHash(passwordEncoder.encode(newPassword));
        return workerRepository.save(worker);
    }

    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return workerRepository.existsByUsername(username);
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return workerRepository.existsByEmail(email);
    }

    private void validateWorker(Worker worker) {
        if (workerRepository.existsByUsername(worker.getUsername())) {
            throw new RuntimeException("Username already exists: " + worker.getUsername());
        }
        
        if (workerRepository.existsByEmail(worker.getEmail())) {
            throw new RuntimeException("Email already exists: " + worker.getEmail());
        }
        
        if (worker.getRole() == null || worker.getRole().getRoleId() == null) {
            throw new RuntimeException("Role is required");
        }
        
        if (!roleRepository.existsById(worker.getRole().getRoleId())) {
            throw new RuntimeException("Role not found with id: " + worker.getRole().getRoleId());
        }
        
        if (worker.getPasswordHash() == null || worker.getPasswordHash().trim().isEmpty()) {
            throw new RuntimeException("Password is required");
        }
        
        if (worker.getPasswordHash().length() < 6) {
            throw new RuntimeException("Password must be at least 6 characters long");
        }
    }

    private void validateWorkerForUpdate(Worker workerDetails, Long currentWorkerId) {
        Optional<Worker> existingWorkerByUsername = workerRepository.findByUsernameAndVisible(workerDetails.getUsername());
        if (existingWorkerByUsername.isPresent() && !existingWorkerByUsername.get().getRowId().equals(currentWorkerId)) {
            throw new RuntimeException("Username already exists: " + workerDetails.getUsername());
        }
        
        Optional<Worker> existingWorkerByEmail = workerRepository.findByEmailAndVisible(workerDetails.getEmail());
        if (existingWorkerByEmail.isPresent() && !existingWorkerByEmail.get().getRowId().equals(currentWorkerId)) {
            throw new RuntimeException("Email already exists: " + workerDetails.getEmail());
        }
        
        if (workerDetails.getRole() == null || workerDetails.getRole().getRoleId() == null) {
            throw new RuntimeException("Role is required");
        }
        
        if (!roleRepository.existsById(workerDetails.getRole().getRoleId())) {
            throw new RuntimeException("Role not found with id: " + workerDetails.getRole().getRoleId());
        }
    }
}