package com.toolrental.repository;

import com.toolrental.entity.Worker;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface WorkerRepository extends JpaRepository<Worker, Long> {

    @Query("SELECT w FROM Worker w WHERE w.visible = true")
    Page<Worker> findAllVisible(Pageable pageable);
    
    @Query("SELECT w FROM Worker w WHERE w.workerId = :workerId AND w.visible = true")
    Optional<Worker> findByWorkerIdAndVisible(@Param("workerId") String workerId);
    
    @Query("SELECT w FROM Worker w WHERE w.username = :username AND w.visible = true")
    Optional<Worker> findByUsernameAndVisible(@Param("username") String username);
    
    @Query("SELECT w FROM Worker w WHERE w.email = :email AND w.visible = true")
    Optional<Worker> findByEmailAndVisible(@Param("email") String email);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    @Query("SELECT w FROM Worker w WHERE w.visible = true AND " +
           "(LOWER(w.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(w.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(w.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(w.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Worker> findBySearchAndVisible(@Param("search") String search, Pageable pageable);
    
    @Query("SELECT w FROM Worker w WHERE w.role.roleId = :roleId AND w.visible = true")
    Page<Worker> findByRoleIdAndVisible(@Param("roleId") Integer roleId, Pageable pageable);
}