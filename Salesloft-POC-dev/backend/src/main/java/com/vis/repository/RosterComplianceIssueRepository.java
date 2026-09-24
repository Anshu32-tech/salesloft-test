package com.vis.repository;

import com.vis.model.RosterComplianceIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RosterComplianceIssueRepository extends JpaRepository<RosterComplianceIssue, Long> {

    List<RosterComplianceIssue> findByRosterId(Long rosterId);
}