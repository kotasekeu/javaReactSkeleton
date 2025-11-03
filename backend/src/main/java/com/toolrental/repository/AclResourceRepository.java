package com.toolrental.repository;

import com.toolrental.entity.AclResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AclResourceRepository extends JpaRepository<AclResource, Integer> {

    Optional<AclResource> findByResourceName(String resourceName);
    
    boolean existsByResourceName(String resourceName);
    
    @Query("SELECT r FROM AclResource r WHERE " +
           "LOWER(r.resourceName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<AclResource> findByResourceNameOrDescriptionContainingIgnoreCase(@Param("search") String search, Pageable pageable);
}