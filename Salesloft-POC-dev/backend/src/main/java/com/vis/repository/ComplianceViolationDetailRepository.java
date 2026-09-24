package com.vis.repository;

import com.vis.model.ComplianceViolationDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplianceViolationDetailRepository extends JpaRepository<ComplianceViolationDetail, Long> {

    List<ComplianceViolationDetail> findByCheckResultId(Long checkResultId);
}