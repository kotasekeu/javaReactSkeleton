package com.toolrental.repository;

import com.toolrental.entity.AclRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AclRoleRepository extends JpaRepository<AclRole, Integer> {

    Optional<AclRole> findByRoleName(String roleName);
    
    boolean existsByRoleName(String roleName);
    
    @Query("SELECT r FROM AclRole r WHERE r.parentRoleId IS NULL")
    Page<AclRole> findRootRoles(Pageable pageable);
    
    @Query("SELECT r FROM AclRole r WHERE r.parentRoleId = :parentId")
    Page<AclRole> findByParentRoleId(@Param("parentId") Integer parentId, Pageable pageable);
    
    @Query("SELECT r FROM AclRole r WHERE " +
           "LOWER(r.roleName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<AclRole> findByRoleNameContainingIgnoreCase(@Param("search") String search, Pageable pageable);
}