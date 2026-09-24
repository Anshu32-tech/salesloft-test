package com.vis;

import com.vis.model.ShiftAssignment;
import com.vis.model.WeeklyRoster;
import com.vis.repository.ShiftAssignmentRepository;
import com.vis.repository.WeeklyRosterRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

<<<<<<< HEAD
import com.vis.model.RosterAssignment;
=======
>>>>>>> 44f5fa6f9929d867111d02524feaf5fb41518e8a
import com.vis.repository.RosterAssignmentRepository;
import com.vis.model.RosterAssignment;

<<<<<<< HEAD
// The Flyway migrations use Postgres-specific DDL, so no embedded database can stand in. Rather than
// depend on a developer's local instance (which left these tests failing on credentials), start a
// throwaway Postgres and let @ServiceConnection point the datasource at it.
=======
>>>>>>> 44f5fa6f9929d867111d02524feaf5fb41518e8a
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class AppTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ShiftAssignmentRepository shiftAssignmentRepository;

    @Autowired
    private WeeklyRosterRepository weeklyRosterRepository;

    @Autowired
    private RosterAssignmentRepository rosterAssignmentRepository;

    @Test
    void saveShiftAssignment_validData_success() {
        ShiftAssignment shift = ShiftAssignment.builder()
                .staffId(1L)
                .facilityId(100L)
                .startTime(LocalDateTime.of(2024, 1, 15, 9, 0))
                .endTime(LocalDateTime.of(2024, 1, 15, 17, 0))
                .shiftType("Nurse")
                .build();

        ShiftAssignment saved = shiftAssignmentRepository.save(shift);

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getStaffId());
        assertEquals(100L, saved.getFacilityId());
        assertEquals(LocalDateTime.of(2024, 1, 15, 9, 0), saved.getStartTime());
    }

    @Test
    void findByStaffIdAndShiftDateBetween_validRange_returnsShifts() {
        ShiftAssignment shift1 = ShiftAssignment.builder()
                .staffId(1L)
                .facilityId(100L)
                .startTime(LocalDateTime.of(2024, 1, 15, 9, 0))
                .endTime(LocalDateTime.of(2024, 1, 15, 17, 0))
                .shiftType("Nurse")
                .build();
        ShiftAssignment shift2 = ShiftAssignment.builder()
                .staffId(1L)
                .facilityId(100L)
                .startTime(LocalDateTime.of(2024, 1, 20, 9, 0))
                .endTime(LocalDateTime.of(2024, 1, 20, 17, 0))
                .shiftType("Nurse")
                .build();
        shiftAssignmentRepository.save(shift1);
        shiftAssignmentRepository.save(shift2);

        List<ShiftAssignment> results = shiftAssignmentRepository.findByStaffIdAndDateRange(
                1L, LocalDateTime.of(2024, 1, 1, 0, 0), LocalDateTime.of(2024, 1, 31, 23, 59)
        );

        assertEquals(2, results.size());
    }

    @Test
    void findOverlappingAssignments_overlappingShifts_returnsOverlaps() {
        ShiftAssignment existing = ShiftAssignment.builder()
                .staffId(1L)
                .facilityId(100L)
                .startTime(LocalDateTime.of(2024, 1, 15, 9, 0))
                .endTime(LocalDateTime.of(2024, 1, 15, 17, 0))
                .shiftType("Nurse")
                .build();
        ShiftAssignment saved = shiftAssignmentRepository.save(existing);

        List<ShiftAssignment> overlaps = shiftAssignmentRepository.findOverlappingShifts(
                1L, LocalDateTime.of(2024, 1, 15, 14, 0), LocalDateTime.of(2024, 1, 15, 22, 0)
        );

        assertEquals(1, overlaps.size());
        assertEquals(saved.getId(), overlaps.get(0).getId());
    }

    @Test
    void findOverlappingAssignments_noOverlap_returnsEmpty() {
        ShiftAssignment existing = ShiftAssignment.builder()
                .staffId(1L)
                .facilityId(100L)
                .startTime(LocalDateTime.of(2024, 1, 15, 9, 0))
                .endTime(LocalDateTime.of(2024, 1, 15, 17, 0))
                .shiftType("Nurse")
                .build();
        shiftAssignmentRepository.save(existing);

        List<ShiftAssignment> overlaps = shiftAssignmentRepository.findOverlappingShifts(
                1L, LocalDateTime.of(2024, 1, 15, 18, 0), LocalDateTime.of(2024, 1, 15, 22, 0)
        );

        assertEquals(0, overlaps.size());
    }

    @Test
    void findByFacilityIdAndShiftDateBetween_validRange_returnsShifts() {
        ShiftAssignment shift = ShiftAssignment.builder()
                .staffId(1L)
                .facilityId(100L)
                .startTime(LocalDateTime.of(2024, 1, 15, 9, 0))
                .endTime(LocalDateTime.of(2024, 1, 15, 17, 0))
                .shiftType("Nurse")
                .build();
        shiftAssignmentRepository.save(shift);

        List<ShiftAssignment> results = shiftAssignmentRepository.findByFilters(
                100L, null
        );

        assertEquals(1, results.size());
    }

    @Test
    void saveWeeklyRoster_validData_success() {
        WeeklyRoster roster = new WeeklyRoster(
                100L, LocalDate.of(2024, 1, 15), LocalDate.of(2024, 1, 21)
        );
        roster.setStatus("DRAFT");

        WeeklyRoster saved = weeklyRosterRepository.save(roster);

        assertNotNull(saved.getId());
        assertEquals(100L, saved.getFacilityId());
        assertEquals(LocalDate.of(2024, 1, 15), saved.getWeekStartDate());
        assertEquals("DRAFT", saved.getStatus());
    }

    @Test
    void findByFacilityIdAndWeekStartDate_existingRoster_returnsRoster() {
        WeeklyRoster roster = new WeeklyRoster(
                100L, LocalDate.of(2024, 1, 15), LocalDate.of(2024, 1, 21)
        );
        weeklyRosterRepository.save(roster);

        Optional<WeeklyRoster> result = weeklyRosterRepository.findByFacilityIdAndWeekStartDate(
                100L, LocalDate.of(2024, 1, 15)
        );

        assertTrue(result.isPresent());
        assertEquals(100L, result.get().getFacilityId());
    }

    @Test
    void findByFacilityIdAndWeekStartDate_notFound_returnsEmpty() {
        Optional<WeeklyRoster> result = weeklyRosterRepository.findByFacilityIdAndWeekStartDate(
                999L, LocalDate.of(2024, 1, 15)
        );

        assertFalse(result.isPresent());
    }

    @Test
    void findByFacilityIdAndStatus_matchingStatus_returnsRosters() {
        WeeklyRoster roster1 = new WeeklyRoster(
                100L, LocalDate.of(2024, 1, 15), LocalDate.of(2024, 1, 21)
        );
        roster1.setStatus("DRAFT");
        WeeklyRoster roster2 = new WeeklyRoster(
                100L, LocalDate.of(2024, 1, 22), LocalDate.of(2024, 1, 28)
        );
        roster2.setStatus("PUBLISHED");
        weeklyRosterRepository.save(roster1);
        weeklyRosterRepository.save(roster2);

        List<WeeklyRoster> results = weeklyRosterRepository.findByFacilityIdAndStatus(100L, "DRAFT");

        assertEquals(1, results.size());
        assertEquals("DRAFT", results.get(0).getStatus());
    }

    @Test
    void findByFacilityIdAndWeekStartDateBetween_validRange_returnsRosters() {
        WeeklyRoster roster = new WeeklyRoster(
                100L, LocalDate.of(2024, 1, 15), LocalDate.of(2024, 1, 21)
        );
        weeklyRosterRepository.save(roster);

        List<WeeklyRoster> results = weeklyRosterRepository.findByFacilityIdAndWeekStartDateBetween(
                100L, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31)
        );

        assertEquals(1, results.size());
    }

    @Test
    void findPublishedAssignmentsByStaffAndDateRange_rosterPersistedAsUppercasePublished_returnsAssignments() {
        WeeklyRoster roster = new WeeklyRoster(
                100L, LocalDate.of(2024, 1, 15), LocalDate.of(2024, 1, 21)
        );
        roster.setStatus("PUBLISHED");
        WeeklyRoster savedRoster = weeklyRosterRepository.save(roster);

        RosterAssignment assignment = new RosterAssignment();
        assignment.setRosterId(savedRoster.getId());
        assignment.setStaffId(1L);
        assignment.setShiftType("MORNING");
        assignment.setAssignmentDate(LocalDate.of(2024, 1, 16));
        assignment.setStartTime(LocalTime.of(9, 0));
        assignment.setEndTime(LocalTime.of(17, 0));
        rosterAssignmentRepository.save(assignment);

        List<RosterAssignment> results = rosterAssignmentRepository.findPublishedAssignmentsByStaffAndDateRange(
                1L, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31)
        );

        assertEquals(1, results.size());
        assertEquals(1L, results.get(0).getStaffId());
    }

    @Test
    void findPublishedAssignmentsByStaffAndDateRange_rosterStillDraft_returnsEmpty() {
        WeeklyRoster roster = new WeeklyRoster(
                100L, LocalDate.of(2024, 1, 15), LocalDate.of(2024, 1, 21)
        );
        roster.setStatus("DRAFT");
        WeeklyRoster savedRoster = weeklyRosterRepository.save(roster);

        RosterAssignment assignment = new RosterAssignment();
        assignment.setRosterId(savedRoster.getId());
        assignment.setStaffId(1L);
        assignment.setShiftType("MORNING");
        assignment.setAssignmentDate(LocalDate.of(2024, 1, 16));
        assignment.setStartTime(LocalTime.of(9, 0));
        assignment.setEndTime(LocalTime.of(17, 0));
        rosterAssignmentRepository.save(assignment);

        List<RosterAssignment> results = rosterAssignmentRepository.findPublishedAssignmentsByStaffAndDateRange(
                1L, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31)
        );

        assertEquals(0, results.size());
    }
}