package com.vis.service;

import com.vis.model.ComplianceResult;
import com.vis.model.HolidayEntry;
import com.vis.model.LaborLawRule;
import com.vis.model.RosterAssignment;
import com.vis.model.WeeklyRoster;
import com.vis.repository.StaffRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Guards the distinction between "checked and compliant" and "never checked". With no labor law
 * rules configured the engine used to fall through to PASS, so the UI told a manager a roster that
 * had one person on 48 hours "meets all compliance requirements and is ready to publish".
 */
class ComplianceValidationEngineTest {

    private static final LocalDate WEEK_START = LocalDate.of(2026, 8, 10);

    private final ComplianceValidationEngine engine =
            new ComplianceValidationEngine(mock(StaffRepository.class));

    private WeeklyRoster roster() {
        return new WeeklyRoster(100L, WEEK_START, WEEK_START.plusDays(6));
    }

    private RosterAssignment assignment(long staffId, LocalDate date, int startHour, int endHour) {
        RosterAssignment a = new RosterAssignment();
        a.setAssignmentId(staffId * 100 + startHour);
        a.setStaffId(staffId);
        a.setAssignmentDate(date);
        a.setStartTime(LocalTime.of(startHour, 0));
        a.setEndTime(LocalTime.of(endHour, 0));
        return a;
    }

    private LaborLawRule maxWeeklyHours(double limit) {
        LaborLawRule rule = new LaborLawRule();
        rule.setRuleCode("MAX_WEEKLY_HOURS");
        rule.setRuleParameters("{\"max_hours\": " + limit + "}");
        return rule;
    }

    @Test
    void noRulesConfigured_reportsNotEvaluatedRatherThanPass() {
        ComplianceResult result = engine.evaluate(
                roster(),
                List.of(assignment(1L, WEEK_START, 6, 14)),
                Collections.emptyList(),
                Collections.emptyList());

        assertEquals("NOT_EVALUATED", result.getStatus());
        assertNotEquals("PASS", result.getStatus(), "An unchecked roster must never claim to pass");
        assertTrue(result.getSummary().toLowerCase().contains("no labor law rules"),
                "The summary should say why nothing was evaluated: " + result.getSummary());
    }

    @Test
    void noRulesConfigured_stillReportsHolidayWarnings() {
        HolidayEntry holiday = new HolidayEntry();
        holiday.setHolidayDate(WEEK_START);
        holiday.setHolidayName("Public Holiday");

        ComplianceResult result = engine.evaluate(
                roster(),
                List.of(assignment(1L, WEEK_START, 6, 14)),
                Collections.emptyList(),
                List.of(holiday));

        // Holiday checks don't depend on labor law rules, so the new branch must not swallow them.
        assertEquals("NOT_EVALUATED", result.getStatus());
        assertEquals(1, result.getWarnings().size());
        assertEquals("HOLIDAY_ASSIGNMENT", result.getWarnings().get(0).getRuleReference());
    }

    @Test
    void rulesConfiguredAndRespected_stillReportsPass() {
        // Guards against the new branch hijacking the genuine pass case.
        ComplianceResult result = engine.evaluate(
                roster(),
                List.of(assignment(1L, WEEK_START, 6, 14)),
                List.of(maxWeeklyHours(40)),
                Collections.emptyList());

        assertEquals("PASS", result.getStatus());
    }

    @Test
    void rulesConfiguredAndBreached_reportsBlockingViolation() {
        // 7 x 8h = 56 hours against a 40 hour limit.
        List<RosterAssignment> week = List.of(
                assignment(1L, WEEK_START, 6, 14),
                assignment(1L, WEEK_START.plusDays(1), 6, 14),
                assignment(1L, WEEK_START.plusDays(2), 6, 14),
                assignment(1L, WEEK_START.plusDays(3), 6, 14),
                assignment(1L, WEEK_START.plusDays(4), 6, 14),
                assignment(1L, WEEK_START.plusDays(5), 6, 14),
                assignment(1L, WEEK_START.plusDays(6), 6, 14));

        ComplianceResult result = engine.evaluate(
                roster(), week, List.of(maxWeeklyHours(40)), Collections.emptyList());

        assertEquals("BLOCKING_VIOLATION", result.getStatus());
        assertEquals(1, result.getViolations().size());
        assertEquals("BLOCKING", result.getViolations().get(0).getSeverity());
    }
}
