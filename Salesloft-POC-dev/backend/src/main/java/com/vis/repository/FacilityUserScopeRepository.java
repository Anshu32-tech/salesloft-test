package com.vis.repository;

import com.vis.model.FacilityUserScope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FacilityUserScopeRepository extends JpaRepository<FacilityUserScope, Long> {
    
    Optional<FacilityUserScope> findByUserId(Long userId);
}