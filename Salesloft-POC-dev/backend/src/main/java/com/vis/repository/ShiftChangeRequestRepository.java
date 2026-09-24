package com.vis.repository;

import com.vis.model.ShiftChangeRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShiftChangeRequestRepository extends JpaRepository<ShiftChangeRequest, Long> {
    
    @Query("SELECT scr FROM ShiftChangeRequest scr WHERE (:status IS NULL OR scr.status = :status) ORDER BY scr.submittedAt DESC")
    List<ShiftChangeRequest> findPendingByFacilityId(
            @Param("status") String status);

    List<ShiftChangeRequest> findByStaffIdOrderBySubmittedAtDesc(Long staffId);
}
