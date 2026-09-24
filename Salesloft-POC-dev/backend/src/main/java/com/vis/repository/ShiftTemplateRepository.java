package com.vis.repository;

import com.vis.model.ShiftTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShiftTemplateRepository extends JpaRepository<ShiftTemplate, Long> {
    
    List<ShiftTemplate> findByFacilityId(Long facilityId);
}