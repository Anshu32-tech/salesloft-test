package com.vis.repository;

import com.vis.model.RosterAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface RosterAssignmentRepository extends JpaRepository<RosterAssignment, Long> {

    List<RosterAssignment> findByRosterId(Long rosterId);

    @Query("SELECT ra FROM RosterAssignment ra WHERE ra.staffId = :staffId " +
           "AND ra.startTime < :endTime " +
           "AND ra.endTime > :startTime")
    List<RosterAssignment> findOverlappingAssignments(
            @Param("staffId") Long staffId,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime);

    @Modifying
    @Query("DELETE FROM RosterAssignment ra WHERE ra.rosterId = :rosterId")
    void deleteByRosterId(@Param("rosterId") Long rosterId);

    @Query("SELECT ra FROM RosterAssignment ra " +
           "JOIN WeeklyRoster wr ON ra.rosterId = wr.id " +
           "WHERE ra.staffId = :staffId " +
           "AND ra.assignmentDate BETWEEN :startDate AND :endDate " +
           "AND wr.status = 'PUBLISHED' " +
           "ORDER BY ra.assignmentDate, ra.startTime")
    List<RosterAssignment> findPublishedAssignmentsByStaffAndDateRange(
            @Param("staffId") Long staffId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
