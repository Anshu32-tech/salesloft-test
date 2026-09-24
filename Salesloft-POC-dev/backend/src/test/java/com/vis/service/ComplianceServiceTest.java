package com.vis.service;

import com.vis.dto.ComplianceCheckResponse;
import com.vis.dto.RosterComplianceResponse;
import com.vis.dto.ViolationDto;
import com.vis.dto.WarningDto;
import com.vis.model.*;
import com.vis.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComplianceServiceTest {

    @Mock private WeeklyRosterRepository rosterRepository;
    @Mock private RosterAssignmentRepository assignmentRepository;
    @Mock private ComplianceCheckResultRepository checkResultRepository;
    @Mock private ComplianceViolationDetailRepository violationDetailRepository;
    @Mock private LaborLawRuleRepository laborLawRuleRepository;
    @Mock private HolidayEntryRepository holidayEntryRepository;
    @Mock private ComplianceValidationEngine validationEngine;

    private ComplianceService complianceService;

    @BeforeEach
    void setUp() {
        complianceService = new ComplianceService(
                rosterRepository, assignmentRepository, checkResultRepository,
                violationDetailRepository, laborLawRuleRepository, holidayEntryRepository,
                validationEngine);
    }

    @Test
    void checkCompliance_usesRosterOwnWeek_notTodaysDate() {
        Long rosterId = 1L;
        Long facilityId = 100L;
        LocalDate rosterWeekStart = LocalDate.now().plusMonths(3).with(java.time.DayOfWeek.MONDAY);
        LocalDate rosterWeekEnd = rosterWeekStart.plusDays(6);

        WeeklyRoster roster = new WeeklyRoster(facilityId, rosterWeekStart, rosterWeekEnd);
        when(rosterRepository.findById(rosterId)).thenReturn(Optional.of(roster));

        RosterAssignment assignment = new RosterAssignment();
        assignment.setStaffId(1L);
        when(assignmentRepository.findByRosterId(rosterId)).thenReturn(List.of(assignment));

        when(laborLawRuleRepository.findApplicableRules(eq(facilityId), anyString(), any()))
                .thenReturn(Collections.emptyList());
        when(holidayEntryRepository.findApplicableHolidays(eq(facilityId), anyString(), any(), any()))
                .thenReturn(Collections.emptyList());

        ComplianceResult validationResult = new ComplianceResult();
        validationResult.setStatus("PASS");
        when(validationEngine.evaluate(eq(roster), anyList(), anyList(), anyList()))
                .thenReturn(validationResult);

        ComplianceCheckResult savedCheckResult = new ComplianceCheckResult();
        savedCheckResult.setId(1L);
        savedCheckResult.setRosterId(rosterId);
        savedCheckResult.setStatus("PASS");
        savedCheckResult.setTimestamp(Instant.now());
        when(checkResultRepository.save(any())).thenReturn(savedCheckResult);

        complianceService.checkCompliance(rosterId, facilityId, "corr-1");

        ArgumentCaptor<LocalDate> startCaptor = ArgumentCaptor.forClass(LocalDate.class);
        ArgumentCaptor<LocalDate> endCaptor = ArgumentCaptor.forClass(LocalDate.class);
        verify(holidayEntryRepository).findApplicableHolidays(eq(facilityId), anyString(), startCaptor.capture(), endCaptor.capture());

        assertEquals(rosterWeekStart, startCaptor.getValue());
        assertEquals(rosterWeekEnd, endCaptor.getValue());
        assertNotEquals(LocalDate.now().with(java.time.DayOfWeek.MONDAY), startCaptor.getValue());
    }

    @Test
    void getRosterComplianceView_onlyNonBlockingWarnings_doesNotBlockPublish() {
        Long rosterId = 2L;
        Long facilityId = 100L;
        LocalDate weekStart = LocalDate.of(2026, 8, 3);
        WeeklyRoster roster = new WeeklyRoster(facilityId, weekStart, weekStart.plusDays(6));
        when(rosterRepository.findById(rosterId)).thenReturn(Optional.of(roster));

        RosterAssignment assignment = new RosterAssignment();
        assignment.setStaffId(1L);
        when(assignmentRepository.findByRosterId(rosterId)).thenReturn(List.of(assignment));
        when(laborLawRuleRepository.findApplicableRules(eq(facilityId), anyString(), any()))
                .thenReturn(Collections.emptyList());
        when(holidayEntryRepository.findApplicableHolidays(eq(facilityId), anyString(), any(), any()))
                .thenReturn(Collections.emptyList());

        // Only a non-blocking warning was found - the roster otherwise passed.
        ComplianceResult validationResult = new ComplianceResult();
        validationResult.setStatus("WARNING");
        validationResult.getWarnings().add(new ComplianceResult.Warning("REST_HOURS", "Non-blocking rest warning"));
        when(validationEngine.evaluate(eq(roster), anyList(), anyList(), anyList()))
                .thenReturn(validationResult);

        ComplianceCheckResult savedCheckResult = new ComplianceCheckResult();
        savedCheckResult.setId(1L);
        savedCheckResult.setRosterId(rosterId);
        savedCheckResult.setStatus("WARNING");
        savedCheckResult.setTimestamp(Instant.now());
        when(checkResultRepository.save(any())).thenReturn(savedCheckResult);

        RosterComplianceResponse response = complianceService.getRosterComplianceView(rosterId, "corr-2");

        // A single warning must not block publish - only a BLOCKING_VIOLATION status should.
        assertEquals("WARNING", response.getOverallStatus());
        assertFalse(response.isPublishBlocked());
        assertEquals(1, response.getViolations().size());
        assertEquals("WARNING", response.getViolations().get(0).getSeverity());
    }

    @Test
    void getRosterComplianceView_notEvaluated_isReportedAsSuchAndStillPublishable() {
        Long rosterId = 3L;
        Long facilityId = 100L;
        LocalDate weekStart = LocalDate.of(2026, 8, 10);
        WeeklyRoster roster = new WeeklyRoster(facilityId, weekStart, weekStart.plusDays(6));
        when(rosterRepository.findById(rosterId)).thenReturn(Optional.of(roster));

        RosterAssignment assignment = new RosterAssignment();
        assignment.setStaffId(1L);
        when(assignmentRepository.findByRosterId(rosterId)).thenReturn(List.of(assignment));
        when(laborLawRuleRepository.findApplicableRules(eq(facilityId), anyString(), any()))
                .thenReturn(Collections.emptyList());
        when(holidayEntryRepository.findApplicableHolidays(eq(facilityId), anyString(), any(), any()))
                .thenReturn(Collections.emptyList());

        ComplianceResult validationResult = new ComplianceResult();
        validationResult.setStatus("NOT_EVALUATED");
        when(validationEngine.evaluate(eq(roster), anyList(), anyList(), anyList()))
                .thenReturn(validationResult);

        ComplianceCheckResult savedCheckResult = new ComplianceCheckResult();
        savedCheckResult.setId(1L);
        savedCheckResult.setRosterId(rosterId);
        savedCheckResult.setStatus("NOT_EVALUATED");
        savedCheckResult.setTimestamp(Instant.now());
        when(checkResultRepository.save(any())).thenReturn(savedCheckResult);

        RosterComplianceResponse response = complianceService.getRosterComplianceView(rosterId, "corr-3");

        // Surfaced verbatim rather than collapsed into PASS, but publishing is a configuration
        // problem here, not a detected violation, so it stays permitted.
        assertEquals("NOT_EVALUATED", response.getOverallStatus());
        assertFalse(response.isPublishBlocked());
    }
}
