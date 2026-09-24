package com.vis.repository;

import com.vis.model.LaborLawRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LaborLawRuleRepository extends JpaRepository<LaborLawRule, Long> {

    @Query("SELECT r FROM LaborLawRule r WHERE " +
            "(r.facilityId = :facilityId OR r.facilityId IS NULL) AND " +
            "(r.region = :region OR r.region IS NULL) AND " +
            "r.effectiveDate <= :checkDate AND " +
            "(r.endDate IS NULL OR r.endDate >= :checkDate)")
    List<LaborLawRule> findApplicableRules(
            @Param("facilityId") Long facilityId,
            @Param("region") String region,
            @Param("checkDate") LocalDate checkDate);

    @Query("SELECT r FROM LaborLawRule r WHERE r.facilityId = :facilityId OR r.facilityId IS NULL")
    List<LaborLawRule> findByFacilityIdOrGlobal(@Param("facilityId") Long facilityId);
}