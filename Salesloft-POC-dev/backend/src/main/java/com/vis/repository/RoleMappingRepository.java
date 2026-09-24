package com.vis.repository;

import com.vis.model.RoleMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleMappingRepository extends JpaRepository<RoleMapping, Long> {
    
    Optional<RoleMapping> findByUserId(Long userId);
}