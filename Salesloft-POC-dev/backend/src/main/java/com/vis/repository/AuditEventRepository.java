package com.vis.repository;

import com.vis.model.AuditEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {

    List<AuditEvent> findByEntityTypeAndEntityIdOrderByTimestampDesc(String entityType, Long entityId);

    List<AuditEvent> findByActorAndTimestampBetweenOrderByTimestampDesc(
            String actor, Instant startTime, Instant endTime);

    List<AuditEvent> findByContextCorrelationIdOrderByTimestampDesc(String correlationId);

    List<AuditEvent> findByContextFacilityIdOrderByTimestampDesc(Long facilityId);

    List<AuditEvent> findByContextRosterWeekOrderByTimestampDesc(String rosterWeek);

    @Query("SELECT ae FROM AuditEvent ae WHERE ae.actionType = :actionType " +
           "AND ae.timestamp BETWEEN :startTime AND :endTime ORDER BY ae.timestamp DESC")
    List<AuditEvent> findByActionTypeAndTimestampBetween(
            @Param("actionType") String actionType,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime);

    @Query("SELECT ae FROM AuditEvent ae WHERE ae.resultStatus IN ('FAILURE', 'PARTIAL') " +
           "ORDER BY ae.timestamp DESC")
    List<AuditEvent> findFailedAuditEvents();

    @Query("SELECT ae FROM AuditEvent ae WHERE ae.contextFacilityId = :facilityId " +
           "AND (CAST(:entityType AS text) IS NULL OR ae.entityType = :entityType) " +
           "AND (CAST(:entityId AS long) IS NULL OR ae.entityId = :entityId) " +
           "AND (CAST(:startDate AS timestamp) IS NULL OR ae.timestamp >= :startDate) " +
           "AND (CAST(:endDate AS timestamp) IS NULL OR ae.timestamp <= :endDate) " +
           "AND (CAST(:actorId AS text) IS NULL OR ae.actor = :actorId) " +
           "AND (CAST(:action AS text) IS NULL OR ae.actionType = :action) " +
           "ORDER BY ae.timestamp DESC")
    Page<AuditEvent> findByFacilityIdAndFilters(
            @Param("facilityId") Long facilityId,
            @Param("entityType") String entityType,
            @Param("entityId") Long entityId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            @Param("actorId") String actorId,
            @Param("action") String action,
            Pageable pageable);
}
