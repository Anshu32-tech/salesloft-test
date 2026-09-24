package com.vis.repository;

import com.vis.model.ShiftAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface ShiftRepository extends JpaRepository<ShiftAssignment, Long> {

    List<ShiftAssignment> findByFacilityIdAndStartTimeBetween(
            Long facilityId, 
            LocalDateTime startTime, 
            LocalDateTime endTime
    );

    @Query("SELECT s FROM ShiftAssignment s WHERE s.staffId = :staffId " +
           "AND s.startTime < :endTime AND s.endTime > :startTime")
    List<ShiftAssignment> findByStaffIdAndStartTimeLessThanAndEndTimeGreaterThan(
            @Param("staffId") Long staffId,
            @Param("endTime") LocalDateTime endTime,
            @Param("startTime") LocalDateTime startTime
    );

    List<ShiftAssignment> findByStaffIdAndStartTimeBetween(
            Long staffId,
            LocalDateTime startTime,
            LocalDateTime endTime
    );
}