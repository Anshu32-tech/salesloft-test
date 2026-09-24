package com.vis.service;

import com.vis.model.*;
import com.vis.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ComplianceValidationEngine {

    private final StaffRepository staffRepository;

    public ComplianceResult evaluate(
            WeeklyRoster roster,
            List<RosterAssignment> assignments,
            List<LaborLawRule> rules,
            List<HolidayEntry> holidays) {

        log.debug("Starting compliance evaluation for roster {} with {} assignments, {} rules, {} holidays",
                roster.getRosterId(), assignments.size(), rules.size(), holidays.size());

        long startTime = System.currentTimeMillis();

        ComplianceResult result = new ComplianceResult();
        result.setViolations(new ArrayList<>());
        result.setWarnings(new ArrayList<>());

        // Evaluate labor law rules
        evaluateLaborLawRules(roster, assignments, rules, holidays, result);

        // Evaluate holiday rules
        evaluateHolidayRules(roster, assignments, holidays, result);

        // Determine overall status
        boolean hasBlockingViolations = result.getViolations().stream()
                .anyMatch(v -> "BLOCKING".equals(v.getSeverity()));

        // With no rules configured, evaluateLaborLawRules has nothing to loop over and cannot
        // produce a violation. Falling through to PASS here told the manager "meets all compliance
        // requirements, ready to publish" about a roster nothing had been checked against. Say what
        // actually happened instead. Holiday warnings above are kept - they don't depend on rules.
        if (rules.isEmpty()) {
            result.setStatus("NOT_EVALUATED");
            result.setSummary(
                    "No labor law rules are configured for this facility; the roster has not been "
                            + "checked against any working-time limits");
            log.warn("Roster {} evaluated with no labor law rules - reporting NOT_EVALUATED",
                    roster.getRosterId());
        } else if (hasBlockingViolations) {
            result.setStatus("BLOCKING_VIOLATION");
            result.setSummary(String.format("Roster has %d blocking violation(s) that must be resolved before publication",
                    result.getViolations().stream().filter(v -> "BLOCKING".equals(v.getSeverity())).count()));
        } else if (!result.getWarnings().isEmpty()) {
            result.setStatus("WARNING");
            result.setSummary(String.format("Roster has %d warning(s) but can be published", result.getWarnings().size()));
        } else {
            result.setStatus("PASS");
            result.setSummary("Roster passes all compliance checks");
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("Compliance evaluation completed for roster {} in {}ms - Status: {}, Violations: {}, Warnings: {}",
                roster.getRosterId(), duration, result.getStatus(),
                result.getViolations().size(), result.getWarnings().size());

        return result;
    }

    private void evaluateLaborLawRules(
            WeeklyRoster roster,
            List<RosterAssignment> assignments,
            List<LaborLawRule> rules,
            List<HolidayEntry> holidays,
            ComplianceResult result) {

        Map<String, Integer> ruleHitCounts = new HashMap<>();

        Map<String, LaborLawRule> ruleMap = new HashMap<>();
        
        // Populate default rule objects
        LaborLawRule defaultWeekly = new LaborLawRule();
        defaultWeekly.setRuleCode("MAX_WEEKLY_HOURS");
        defaultWeekly.setRuleDescription("Maximum weekly working hours");
        ruleMap.put("MAX_WEEKLY_HOURS", defaultWeekly);

        LaborLawRule defaultDaily = new LaborLawRule();
        defaultDaily.setRuleCode("MAX_DAILY_HOURS");
        defaultDaily.setRuleDescription("Maximum daily working hours");
        ruleMap.put("MAX_DAILY_HOURS", defaultDaily);

        LaborLawRule defaultRest = new LaborLawRule();
        defaultRest.setRuleCode("MIN_REST_BETWEEN_SHIFTS");
        defaultRest.setRuleDescription("Minimum rest between shifts");
        ruleMap.put("MIN_REST_BETWEEN_SHIFTS", defaultRest);

        LaborLawRule defaultConsecutive = new LaborLawRule();
        defaultConsecutive.setRuleCode("MAX_CONSECUTIVE_DAYS");
        defaultConsecutive.setRuleDescription("Maximum consecutive working days");
        ruleMap.put("MAX_CONSECUTIVE_DAYS", defaultConsecutive);

        LaborLawRule defaultWeeklyOff = new LaborLawRule();
        defaultWeeklyOff.setRuleCode("WEEKLY_OFF");
        defaultWeeklyOff.setRuleDescription("Weekly off of at least 24 consecutive hours");
        ruleMap.put("WEEKLY_OFF", defaultWeeklyOff);

        LaborLawRule defaultSpreadOver = new LaborLawRule();
        defaultSpreadOver.setRuleCode("MAX_SPREAD_OVER");
        defaultSpreadOver.setRuleDescription("Maximum spread-over limit");
        ruleMap.put("MAX_SPREAD_OVER", defaultSpreadOver);

        LaborLawRule defaultDoctorCoverage = new LaborLawRule();
        defaultDoctorCoverage.setRuleCode("DOCTOR_COVERAGE");
        defaultDoctorCoverage.setRuleDescription("Doctor coverage at all times");
        ruleMap.put("DOCTOR_COVERAGE", defaultDoctorCoverage);

        // Override with DB rules if present
        if (rules != null) {
            for (LaborLawRule rule : rules) {
                ruleMap.put(rule.getRuleCode(), rule);
            }
        }

        for (LaborLawRule rule : ruleMap.values()) {
            switch (rule.getRuleCode()) {
                case "MAX_WEEKLY_HOURS":
                    evaluateMaxWeeklyHours(roster, assignments, rule, result, ruleHitCounts);
                    break;
                case "MAX_DAILY_HOURS":
                    evaluateMaxDailyHours(roster, assignments, rule, result, ruleHitCounts);
                    break;
                case "MIN_REST_BETWEEN_SHIFTS":
                    evaluateMinRestBetweenShifts(roster, assignments, rule, result, ruleHitCounts);
                    break;
                case "MAX_CONSECUTIVE_DAYS":
                    evaluateMaxConsecutiveDays(roster, assignments, rule, result, ruleHitCounts);
                    break;
                case "WEEKLY_OFF":
                    evaluateWeeklyOff(roster, assignments, holidays, rule, result, ruleHitCounts);
                    break;
                case "MAX_SPREAD_OVER":
                    evaluateMaxSpreadOver(roster, assignments, rule, result, ruleHitCounts);
                    break;
                case "DOCTOR_COVERAGE":
                    evaluateDoctorCoverage(roster, assignments, rule, result, ruleHitCounts);
                    break;
                default:
                    log.warn("Unknown rule code: {} - To Be Defined", rule.getRuleCode());
                    break;
            }
        }

        log.debug("Rule hit counts for roster {}: {}", roster.getRosterId(), ruleHitCounts);
    }

    private void evaluateMaxWeeklyHours(
            WeeklyRoster roster,
            List<RosterAssignment> assignments,
            LaborLawRule rule,
            ComplianceResult result,
            Map<String, Integer> ruleHitCounts) {

        double maxWeeklyHours = rule.getMaxHoursPerWeek();

        Map<Long, List<RosterAssignment>> assignmentsByStaff = assignments.stream()
                .collect(Collectors.groupingBy(RosterAssignment::getStaffId));

        for (Map.Entry<Long, List<RosterAssignment>> entry : assignmentsByStaff.entrySet()) {
            Long staffId = entry.getKey();
            List<RosterAssignment> staffAssignments = entry.getValue();

            long totalMinutes = 0;
            for (RosterAssignment a : staffAssignments) {
                long diff = Duration.between(a.getStartTime(), a.getEndTime()).toMinutes();
                if (diff < 0) {
                    diff += 24 * 60;
                }
                totalMinutes += diff;
            }

            double totalHours = totalMinutes / 60.0;

            if (totalHours > maxWeeklyHours) {
                ComplianceResult.Violation violation = new ComplianceResult.Violation();
                violation.setSeverity("BLOCKING");
                violation.setRuleReference(rule.getRuleCode());
                violation.setDescription(String.format(
                        "Staff %d exceeds maximum weekly hours: %.1f hours (limit: %.1f hours)",
                        staffId, totalHours, maxWeeklyHours));
                violation.setAffectedAssignmentIds(staffAssignments.stream()
                        .map(RosterAssignment::getAssignmentId)
                        .collect(Collectors.toList()));
                result.getViolations().add(violation);

                ruleHitCounts.merge(rule.getRuleCode(), 1, Integer::sum);
            }
        }
    }

    private void evaluateMaxDailyHours(
            WeeklyRoster roster,
            List<RosterAssignment> assignments,
            LaborLawRule rule,
            ComplianceResult result,
            Map<String, Integer> ruleHitCounts) {

        double maxDailyHours = rule.getMaxHoursPerDay();

        Map<Long, List<RosterAssignment>> assignmentsByStaff = assignments.stream()
                .collect(Collectors.groupingBy(RosterAssignment::getStaffId));

        for (Map.Entry<Long, List<RosterAssignment>> entry : assignmentsByStaff.entrySet()) {
            Long staffId = entry.getKey();
            List<RosterAssignment> staffAssignments = entry.getValue();

            Map<LocalDate, List<RosterAssignment>> assignmentsByDate = staffAssignments.stream()
                    .collect(Collectors.groupingBy(RosterAssignment::getAssignmentDate));

            for (Map.Entry<LocalDate, List<RosterAssignment>> dateEntry : assignmentsByDate.entrySet()) {
                LocalDate date = dateEntry.getKey();
                List<RosterAssignment> dateAssignments = dateEntry.getValue();

                long dailyMinutes = 0;
                for (RosterAssignment a : dateAssignments) {
                    long diff = Duration.between(a.getStartTime(), a.getEndTime()).toMinutes();
                    if (diff < 0) {
                        diff += 24 * 60;
                    }
                    dailyMinutes += diff;
                }

                double dailyHours = dailyMinutes / 60.0;

                if (dailyHours > maxDailyHours) {
                    ComplianceResult.Violation violation = new ComplianceResult.Violation();
                    violation.setSeverity("BLOCKING");
                    violation.setRuleReference(rule.getRuleCode());
                    violation.setDescription(String.format(
                            "Staff %d exceeds maximum daily hours on %s: %.1f hours (limit: %.1f hours)",
                            staffId, date, dailyHours, maxDailyHours));
                    violation.setAffectedAssignmentIds(dateAssignments.stream()
                            .map(RosterAssignment::getAssignmentId)
                            .collect(Collectors.toList()));
                    result.getViolations().add(violation);

                    ruleHitCounts.merge(rule.getRuleCode(), 1, Integer::sum);
                }
            }
        }
    }

    private void evaluateMandatoryBreaks(
            WeeklyRoster roster,
            List<RosterAssignment> assignments,
            LaborLawRule rule,
            ComplianceResult result,
            Map<String, Integer> ruleHitCounts) {

        double breakAfterHours = rule.getBreakAfterHours();

        for (RosterAssignment assignment : assignments) {
            long shiftMinutes = Duration.between(assignment.getStartTime(), assignment.getEndTime()).toMinutes();
            if (shiftMinutes < 0) {
                shiftMinutes += 24 * 60;
            }
            double shiftHours = shiftMinutes / 60.0;

            if (shiftHours > breakAfterHours) {
                ComplianceResult.Warning warning = new ComplianceResult.Warning();
                warning.setRuleReference(rule.getRuleCode());
                warning.setDescription(String.format(
                        "Assignment %d for staff %d is %.1f hours - verify mandatory break compliance",
                        assignment.getAssignmentId(), assignment.getStaffId(), shiftHours));
                result.getWarnings().add(warning);

                ruleHitCounts.merge(rule.getRuleCode(), 1, Integer::sum);
            }
        }
    }

    private void evaluateMinRestBetweenShifts(
            WeeklyRoster roster,
            List<RosterAssignment> assignments,
            LaborLawRule rule,
            ComplianceResult result,
            Map<String, Integer> ruleHitCounts) {

        double minRestHours = rule.getMinRestHours();

        Map<Long, List<RosterAssignment>> assignmentsByStaff = assignments.stream()
                .collect(Collectors.groupingBy(RosterAssignment::getStaffId));

        for (Map.Entry<Long, List<RosterAssignment>> entry : assignmentsByStaff.entrySet()) {
            Long staffId = entry.getKey();
            List<RosterAssignment> staffAssignments = entry.getValue();

            staffAssignments.sort(Comparator.comparing(RosterAssignment::getAssignmentDate)
                    .thenComparing(RosterAssignment::getStartTime));

            for (int i = 0; i < staffAssignments.size() - 1; i++) {
                RosterAssignment current = staffAssignments.get(i);
                RosterAssignment next = staffAssignments.get(i + 1);

                long dayGap = java.time.temporal.ChronoUnit.DAYS.between(
                        current.getAssignmentDate(), next.getAssignmentDate());
                if (dayGap == 0 || dayGap == 1) {

                    long restMinutes = Duration.between(current.getEndTime(), next.getStartTime()).toMinutes();
                    if (restMinutes < 0) {
                        restMinutes += 24 * 60; // Handle overnight rest
                    }

                    double restHours = restMinutes / 60.0;

                    if (restHours < minRestHours) {
                        ComplianceResult.Violation violation = new ComplianceResult.Violation();
                        violation.setSeverity("BLOCKING");
                        violation.setRuleReference(rule.getRuleCode());
                        violation.setDescription(String.format(
                                "Staff %d has insufficient rest between shifts: %.1f hours (minimum: %.1f hours)",
                                staffId, restHours, minRestHours));
                        violation.setAffectedAssignmentIds(Arrays.asList(
                                current.getAssignmentId(), next.getAssignmentId()));
                        result.getViolations().add(violation);

                        ruleHitCounts.merge(rule.getRuleCode(), 1, Integer::sum);
                    }
                }
            }
        }
    }

    private void evaluateMaxConsecutiveDays(
            WeeklyRoster roster,
            List<RosterAssignment> assignments,
            LaborLawRule rule,
            ComplianceResult result,
            Map<String, Integer> ruleHitCounts) {

        int maxConsecutiveDays = rule.getMaxConsecutiveDays();

        Map<Long, Set<Long>> workDaysByStaff = new HashMap<>();
        for (RosterAssignment assignment : assignments) {
            workDaysByStaff.computeIfAbsent(assignment.getStaffId(), k -> new HashSet<>())
                    .add(assignment.getAssignmentDate().toEpochDay());
        }

        for (Map.Entry<Long, Set<Long>> entry : workDaysByStaff.entrySet()) {
            Long staffId = entry.getKey();
            Set<Long> workDays = entry.getValue();

            List<Long> sortedDays = new ArrayList<>(workDays);
            Collections.sort(sortedDays);

            int consecutiveCount = 1;
            for (int i = 1; i < sortedDays.size(); i++) {
                if (sortedDays.get(i) == sortedDays.get(i - 1) + 1) {
                    consecutiveCount++;
                    if (consecutiveCount > maxConsecutiveDays) {
                        ComplianceResult.Violation violation = new ComplianceResult.Violation();
                        violation.setSeverity("WARNING");
                        violation.setRuleReference(rule.getRuleCode());
                        violation.setDescription(String.format(
                                "Staff %d works %d consecutive days (limit: %d days)",
                                staffId, consecutiveCount, maxConsecutiveDays));
                        violation.setAffectedAssignmentIds(assignments.stream()
                                .filter(a -> a.getStaffId().equals(staffId))
                                .map(RosterAssignment::getAssignmentId)
                                .collect(Collectors.toList()));
                        result.getViolations().add(violation);

                        ruleHitCounts.merge(rule.getRuleCode(), 1, Integer::sum);
                        break;
                    }
                } else {
                    consecutiveCount = 1;
                }
            }
        }
    }

    private void evaluateWeeklyOff(
            WeeklyRoster roster,
            List<RosterAssignment> assignments,
            List<HolidayEntry> holidays,
            LaborLawRule rule,
            ComplianceResult result,
            Map<String, Integer> ruleHitCounts) {

        Set<LocalDate> holidayDates = holidays == null ? Collections.emptySet() : holidays.stream()
                .map(HolidayEntry::getHolidayDate)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        int numHolidays = holidayDates.size();
        int expectedWorkDays = 6 - numHolidays;

        Map<Long, Set<LocalDate>> workDaysByStaff = new HashMap<>();
        for (RosterAssignment a : assignments) {
            if (a.getAssignmentDate() != null) {
                workDaysByStaff.computeIfAbsent(a.getStaffId(), k -> new HashSet<>()).add(a.getAssignmentDate());
            }
        }

        for (Map.Entry<Long, Set<LocalDate>> entry : workDaysByStaff.entrySet()) {
            Long staffId = entry.getKey();
            Set<LocalDate> dates = entry.getValue();
            int daysWorked = dates.size();

            if (daysWorked >= 7) {
                ComplianceResult.Violation violation = new ComplianceResult.Violation();
                violation.setSeverity("BLOCKING");
                violation.setRuleReference(rule.getRuleCode());
                violation.setDescription(String.format(
                        "Staff member %d worked all 7 days with no day off. At least 1 day (24 consecutive hours) of weekly off is mandatory.",
                        staffId));
                violation.setAffectedAssignmentIds(assignments.stream()
                        .filter(a -> a.getStaffId().equals(staffId))
                        .map(RosterAssignment::getAssignmentId)
                        .collect(Collectors.toList()));
                result.getViolations().add(violation);

                ruleHitCounts.merge(rule.getRuleCode(), 1, Integer::sum);
            }
        }
    }

    private void evaluateMaxSpreadOver(
            WeeklyRoster roster,
            List<RosterAssignment> assignments,
            LaborLawRule rule,
            ComplianceResult result,
            Map<String, Integer> ruleHitCounts) {

        double maxSpreadOver = rule.getMaxSpreadOver();

        Map<Long, List<RosterAssignment>> assignmentsByStaff = assignments.stream()
                .collect(Collectors.groupingBy(RosterAssignment::getStaffId));

        for (Map.Entry<Long, List<RosterAssignment>> entry : assignmentsByStaff.entrySet()) {
            Long staffId = entry.getKey();
            List<RosterAssignment> staffAssignments = entry.getValue();

            Map<LocalDate, List<RosterAssignment>> assignmentsByDate = staffAssignments.stream()
                    .collect(Collectors.groupingBy(RosterAssignment::getAssignmentDate));

            for (Map.Entry<LocalDate, List<RosterAssignment>> dateEntry : assignmentsByDate.entrySet()) {
                LocalDate date = dateEntry.getKey();
                List<RosterAssignment> dateAssignments = dateEntry.getValue();

                if (dateAssignments.size() <= 1) {
                    continue;
                }

                LocalTime minStart = null;
                LocalTime maxEnd = null;

                for (RosterAssignment a : dateAssignments) {
                    if (minStart == null || a.getStartTime().isBefore(minStart)) {
                        minStart = a.getStartTime();
                    }
                    if (maxEnd == null || a.getEndTime().isAfter(maxEnd)) {
                        maxEnd = a.getEndTime();
                    }
                }

                if (minStart != null && maxEnd != null) {
                    long spreadMinutes = Duration.between(minStart, maxEnd).toMinutes();
                    if (spreadMinutes < 0) {
                        spreadMinutes += 24 * 60;
                    }
                    double spreadHours = spreadMinutes / 60.0;

                    if (spreadHours > maxSpreadOver) {
                        ComplianceResult.Violation violation = new ComplianceResult.Violation();
                        violation.setSeverity("BLOCKING");
                        violation.setRuleReference(rule.getRuleCode());
                        violation.setDescription(String.format(
                                "Staff %d exceeds maximum spread-over of %.1f hours on %s: spread-over was %.1f hours",
                                staffId, maxSpreadOver, date, spreadHours));
                        violation.setAffectedAssignmentIds(dateAssignments.stream()
                                .map(RosterAssignment::getAssignmentId)
                                .collect(Collectors.toList()));
                        result.getViolations().add(violation);

                        ruleHitCounts.merge(rule.getRuleCode(), 1, Integer::sum);
                    }
                }
            }
        }
    }

    private void evaluateDoctorCoverage(
            WeeklyRoster roster,
            List<RosterAssignment> assignments,
            LaborLawRule rule,
            ComplianceResult result,
            Map<String, Integer> ruleHitCounts) {

        List<Staff> staffMembers = staffRepository.findByFacilityId(roster.getFacilityId());
        Map<Long, String> staffRoles = staffMembers.stream()
                .collect(Collectors.toMap(Staff::getId, Staff::getRole, (r1, r2) -> r1));

        LocalDate weekStart = roster.getWeekStartDate();
        if (weekStart == null) {
            return;
        }

        String[] shiftTypes = {"MORNING", "AFTERNOON", "NIGHT"};

        for (int dayOffset = 0; dayOffset < 7; dayOffset++) {
            LocalDate date = weekStart.plusDays(dayOffset);
            for (String shiftType : shiftTypes) {
                List<RosterAssignment> slotAssignments = assignments.stream()
                        .filter(a -> a.getAssignmentDate().equals(date) &&
                                     shiftType.equalsIgnoreCase(a.getShiftType()))
                        .collect(Collectors.toList());

                boolean hasDoctor = slotAssignments.stream()
                        .anyMatch(a -> "DOCTOR".equalsIgnoreCase(staffRoles.get(a.getStaffId())));

                if (!hasDoctor) {
                    ComplianceResult.Warning warning = new ComplianceResult.Warning();
                    warning.setRuleReference(rule.getRuleCode());
                    warning.setDescription(String.format(
                            "Operational Rule: No Doctor scheduled on %s shift of %s",
                            shiftType, date));
                    result.getWarnings().add(warning);

                    ruleHitCounts.merge(rule.getRuleCode(), 1, Integer::sum);
                }
            }
        }
    }

    private void evaluateHolidayRules(
            WeeklyRoster roster,
            List<RosterAssignment> assignments,
            List<HolidayEntry> holidays,
            ComplianceResult result) {

        if (holidays.isEmpty()) {
            return;
        }

        Set<LocalDate> holidayDates = holidays.stream()
                .map(HolidayEntry::getHolidayDate)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        for (RosterAssignment assignment : assignments) {
            LocalDate assignmentDate = assignment.getAssignmentDate();
            if (assignmentDate == null) {
                continue;
            }

            if (holidayDates.contains(assignmentDate)) {
                ComplianceResult.Violation violation = new ComplianceResult.Violation();
                violation.setSeverity("BLOCKING");
                violation.setRuleReference("HOLIDAY_ASSIGNMENT");
                violation.setDescription(String.format(
                        "Staff %d is assigned to a shift on holiday %s. Shift assignments on holidays are strictly forbidden.",
                        assignment.getStaffId(), assignmentDate));
                violation.setAffectedAssignmentIds(Collections.singletonList(assignment.getAssignmentId()));
                result.getViolations().add(violation);
            }
        }

        log.debug("Holiday evaluation completed for roster {} - {} holidays in period",
                roster.getRosterId(), holidays.size());
    }

}