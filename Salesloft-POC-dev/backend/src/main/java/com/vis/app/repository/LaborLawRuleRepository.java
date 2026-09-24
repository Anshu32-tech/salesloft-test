package com.vis.app.repository;

import com.vis.app.model.LaborLawRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository("appLaborLawRuleRepository")
public interface LaborLawRuleRepository extends JpaRepository<LaborLawRule, Long> {

    @Query("SELECT r FROM LaborLawRule r WHERE " +
           "(:facilityId IS NULL OR r.facilityId = :facilityId) AND " +
           "(:region IS NULL OR r.region = :region) AND " +
           "(:effectiveDateFrom IS NULL OR r.effectiveDate >= :effectiveDateFrom) AND " +
           "(:effectiveDateTo IS NULL OR r.effectiveDate <= :effectiveDateTo)")
    Page<LaborLawRule> findByFilters(
            @Param("facilityId") Long facilityId,
            @Param("region") String region,
            @Param("effectiveDateFrom") LocalDate effectiveDateFrom,
            @Param("effectiveDateTo") LocalDate effectiveDateTo,
            Pageable pageable);

    @Query("SELECT r FROM LaborLawRule r WHERE " +
           "r.facilityId = :facilityId AND " +
           "r.region = :region AND " +
           "r.effectiveDate <= :effectiveDate " +
           "ORDER BY r.effectiveDate DESC")
    List<LaborLawRule> findEffectiveRules(
            @Param("facilityId") Long facilityId,
            @Param("region") String region,
            @Param("effectiveDate") LocalDate effectiveDate);
}