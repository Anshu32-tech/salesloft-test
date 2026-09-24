package com.vis.repository;

import com.vis.model.ShiftAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShiftAssignmentRepository extends JpaRepository<ShiftAssignment, Long> {

    @Query("SELECT sa FROM ShiftAssignment sa WHERE sa.staffId = :staffId " +
           "AND sa.startTime < :endTime AND sa.endTime > :startTime")
    List<ShiftAssignment> findOverlappingShifts(
            @Param("staffId") Long staffId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("SELECT sa FROM ShiftAssignment sa WHERE sa.staffId = :staffId " +
           "AND sa.id != :excludeId " +
           "AND sa.startTime < :endTime AND sa.endTime > :startTime")
    List<ShiftAssignment> findOverlappingShiftsExcludingId(
            @Param("staffId") Long staffId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("excludeId") Long excludeId
    );

    @Query("SELECT sa FROM ShiftAssignment sa WHERE sa.staffId = :staffId " +
           "AND sa.startTime >= :startDate AND sa.endTime <= :endDate ORDER BY sa.startTime ASC")
    List<ShiftAssignment> findByStaffIdAndDateRange(
            @Param("staffId") Long staffId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT sa FROM ShiftAssignment sa WHERE " +
           "(:facilityId IS NULL OR sa.facilityId = :facilityId) AND " +
           "(:staffId IS NULL OR sa.staffId = :staffId)")
    List<ShiftAssignment> findByFilters(
            @Param("facilityId") Long facilityId,
            @Param("staffId") Long staffId
    );
}