package com.vis.repository;

import com.vis.model.RequestDecisionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RequestDecisionHistoryRepository extends JpaRepository<RequestDecisionHistory, Long> {

    /**
     * Find all decision history records for a specific shift change request
     * Used for audit trail and decision tracking
     */
    List<RequestDecisionHistory> findByShiftChangeRequestIdOrderByDecidedAtDesc(Long shiftChangeRequestId);
}