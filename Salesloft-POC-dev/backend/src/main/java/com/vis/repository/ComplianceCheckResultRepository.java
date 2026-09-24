package com.vis.repository;

import com.vis.model.ComplianceCheckResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplianceCheckResultRepository extends JpaRepository<ComplianceCheckResult, Long> {

    List<ComplianceCheckResult> findByRosterId(Long rosterId);

    Optional<ComplianceCheckResult> findTopByRosterIdOrderByTimestampDesc(Long rosterId);
}