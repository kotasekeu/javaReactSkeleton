package com.toolrental.repository;

import com.toolrental.entity.AclPrivilege;
import com.toolrental.entity.AclRole;
import com.toolrental.entity.AclResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AclPrivilegeRepository extends JpaRepository<AclPrivilege, Integer> {

    @Query("SELECT p FROM AclPrivilege p WHERE p.visible = true")
    Page<AclPrivilege> findAllVisible(Pageable pageable);
    
    @Query("SELECT p FROM AclPrivilege p WHERE p.role = :role AND p.visible = true")
    List<AclPrivilege> findByRoleAndVisible(@Param("role") AclRole role);
    
    @Query("SELECT p FROM AclPrivilege p WHERE p.resource = :resource AND p.visible = true")
    List<AclPrivilege> findByResourceAndVisible(@Param("resource") AclResource resource);
    
    @Query("SELECT p FROM AclPrivilege p WHERE p.role = :role AND p.resource = :resource AND p.visible = true")
    Optional<AclPrivilege> findByRoleAndResourceAndVisible(@Param("role") AclRole role, @Param("resource") AclResource resource);
    
    @Query("SELECT p FROM AclPrivilege p WHERE p.visible = true AND " +
           "(p.role.roleName LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "p.resource.resourceName LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<AclPrivilege> findBySearchAndVisible(@Param("search") String search, Pageable pageable);
}