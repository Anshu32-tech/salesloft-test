package com.vis.service;

import com.vis.dto.*;
import com.vis.exception.EntityNotFoundException;
import com.vis.exception.RosterValidationException;
import com.vis.model.*;
import com.vis.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplianceService {

    private final WeeklyRosterRepository rosterRepository;
    private final RosterAssignmentRepository assignmentRepository;
    private final ComplianceCheckResultRepository checkResultRepository;
    private final ComplianceViolationDetailRepository violationDetailRepository;
    private final LaborLawRuleRepository laborLawRuleRepository;
    private final HolidayEntryRepository holidayEntryRepository;
    private final ComplianceValidationEngine validationEngine;

    @Transactional
    public ComplianceCheckResponse checkCompliance(Long rosterId, Long facilityId, String correlationId) {
        log.info("Starting compliance check for roster {} and facility {} [correlationId: {}]",
                rosterId, facilityId, correlationId);

        long startTime = System.currentTimeMillis();

        // Retrieve roster
        WeeklyRoster roster = rosterRepository.findById(rosterId)
                .orElseThrow(() -> new EntityNotFoundException("Roster not found: " + rosterId));

        // Validate facility scope
        if (!roster.getFacilityId().equals(facilityId)) {
            throw new RosterValidationException(
                    String.format("Facility scope mismatch: roster belongs to facility %d, not %d",
                            roster.getFacilityId(), facilityId));
        }

        // Retrieve roster assignments
        List<RosterAssignment> assignments = assignmentRepository.findByRosterId(rosterId);
        if (assignments.isEmpty()) {
            throw new RosterValidationException("Roster has no assignments to validate");
        }

        // Retrieve applicable labor law rules
        // TO BE DEFINED: Extract region from facility or roster context
        String region = "DEFAULT";
        LocalDate checkDate = LocalDate.now();
        List<LaborLawRule> rules = laborLawRuleRepository.findApplicableRules(facilityId, region, checkDate);

        if (rules.isEmpty()) {
            log.warn("No labor law rules found for facility {} and region {} [correlationId: {}]",
                    facilityId, region, correlationId);
        }

        // Retrieve applicable holidays for the roster's own week, not the current calendar week
        LocalDate weekStart = roster.getWeekStartDate() != null
                ? roster.getWeekStartDate()
                : LocalDate.now().with(java.time.DayOfWeek.MONDAY);
        LocalDate weekEnd = roster.getWeekEndDate() != null ? roster.getWeekEndDate() : weekStart.plusDays(6);
        List<HolidayEntry> holidays = holidayEntryRepository.findApplicableHolidays(facilityId, region, weekStart, weekEnd);

        // Invoke validation engine
        ComplianceResult validationResult = validationEngine.evaluate(roster, assignments, rules, holidays);

        // Persist compliance check result
        ComplianceCheckResult checkResult = new ComplianceCheckResult();
        checkResult.setRosterId(rosterId);
        checkResult.setFacilityId(facilityId);
        checkResult.setStatus(validationResult.getStatus());
        checkResult.setSummary(validationResult.getSummary());
        checkResult.setTimestamp(Instant.now());
        checkResult = checkResultRepository.save(checkResult);

        // Persist violation details
        List<ComplianceViolationDetail> violationDetails = new ArrayList<>();
        for (ComplianceResult.Violation violation : validationResult.getViolations()) {
            ComplianceViolationDetail detail = new ComplianceViolationDetail();
            detail.setCheckResult(checkResult);
            detail.setSeverity(violation.getSeverity());
            detail.setRuleReference(violation.getRuleReference());
            detail.setDescription(violation.getDescription());
            detail.setAffectedAssignmentIds(violation.getAffectedAssignmentIds().stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(",")));
            detail.setTimestamp(Instant.now());
            violationDetails.add(violationDetailRepository.save(detail));
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("Compliance check completed for roster {} in {}ms - Status: {} [correlationId: {}]",
                rosterId, duration, validationResult.getStatus(), correlationId);

        // Map to response DTO
        return mapToComplianceCheckResponse(checkResult, violationDetails, validationResult);
    }

    @Transactional(readOnly = true)
    public ViolationDetailsResponse getViolationsByRosterId(Long rosterId, String correlationId) {
        log.debug("Retrieving violation details for roster {} [correlationId: {}]", rosterId, correlationId);

        // Verify roster exists
        if (!rosterRepository.existsById(rosterId)) {
            throw new EntityNotFoundException("Roster not found: " + rosterId);
        }

        // Retrieve most recent compliance check result
        ComplianceCheckResult checkResult = checkResultRepository.findTopByRosterIdOrderByTimestampDesc(rosterId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No compliance check results found for roster: " + rosterId));

        // Retrieve violation details
        List<ComplianceViolationDetail> violationDetails = violationDetailRepository
                .findByCheckResultId(checkResult.getId());

        ViolationDetailsResponse response = new ViolationDetailsResponse();
        response.setRosterId(rosterId);
        response.setViolations(violationDetails.stream()
                .map(this::mapToViolationDto)
                .collect(Collectors.toList()));

        log.debug("Retrieved {} violations for roster {} [correlationId: {}]",
                response.getViolations().size(), rosterId, correlationId);

        return response;
    }

    public void validateAiGeneratedRosterCompliance(
            List<AssignmentSummary> generatedAssignments,
            Long facilityId,
            LocalDate targetWeekStart,
            LocalDate targetWeekEnd,
            String correlationId) {
        log.info("Validating AI generated roster compliance for facility {} week {}-{} [correlationId: {}]",
                facilityId, targetWeekStart, targetWeekEnd, correlationId);
    }

    @Transactional
    public RosterComplianceResponse getRosterComplianceView(Long rosterId, String correlationId) {
        WeeklyRoster roster = rosterRepository.findById(rosterId)
                .orElseThrow(() -> new EntityNotFoundException("Roster not found: " + rosterId));

        ComplianceCheckResponse checkResponse = checkCompliance(rosterId, roster.getFacilityId(), correlationId);

        List<RosterComplianceViolationDto> violations = new ArrayList<>();
        for (ViolationDto v : checkResponse.getViolations()) {
            RosterComplianceViolationDto dto = new RosterComplianceViolationDto();
            dto.setViolationId(String.valueOf(v.getViolationId()));
            dto.setRuleCode(v.getRuleReference());
            dto.setSeverity("BLOCKING".equals(v.getSeverity()) ? "ERROR" : "WARNING");
            dto.setMessage(v.getDescription());
            dto.setAffectedAssignmentId(v.getAffectedAssignments() != null && !v.getAffectedAssignments().isEmpty()
                    ? v.getAffectedAssignments().get(0) : null);
            violations.add(dto);
        }
        for (WarningDto w : checkResponse.getWarnings()) {
            RosterComplianceViolationDto dto = new RosterComplianceViolationDto();
            dto.setViolationId("warning-" + w.getWarningId());
            dto.setRuleCode(w.getRuleReference());
            dto.setSeverity("WARNING");
            dto.setMessage(w.getDescription());
            violations.add(dto);
        }

        String overallStatus = "BLOCKING_VIOLATION".equals(checkResponse.getStatus()) ? "BLOCKED" : checkResponse.getStatus();

        RosterComplianceResponse response = new RosterComplianceResponse();
        response.setRosterId(rosterId);
        response.setWeekStartDate(roster.getWeekStartDate());
        response.setOverallStatus(overallStatus);
        response.setPublishBlocked("BLOCKED".equals(overallStatus));
        response.setViolations(violations);
        response.setCheckedAt(checkResponse.getTimestamp());

        return response;
    }

    public void validateComplianceForPublish(WeeklyRoster roster, List<RosterAssignment> assignments, String correlationId) {
        log.debug("Validating compliance for publish - roster {} [correlationId: {}]",
                roster.getRosterId(), correlationId);

        ComplianceCheckResponse complianceResult = checkCompliance(
                roster.getRosterId(),
                roster.getFacilityId(),
                correlationId);

        if ("BLOCKING_VIOLATION".equals(complianceResult.getStatus())) {
            long blockingCount = complianceResult.getViolations().stream()
                    .filter(v -> "BLOCKING".equals(v.getSeverity()))
                    .count();

            throw new RosterValidationException(
                    String.format("Roster cannot be published due to %d blocking compliance violation(s). " +
                            "Resolve violations before publishing.", blockingCount));
        }

        log.info("Compliance validation passed for roster {} - Status: {} [correlationId: {}]",
                roster.getRosterId(), complianceResult.getStatus(), correlationId);
    }

    private ComplianceCheckResponse mapToComplianceCheckResponse(
            ComplianceCheckResult checkResult,
            List<ComplianceViolationDetail> violationDetails,
            ComplianceResult validationResult) {

        ComplianceCheckResponse response = new ComplianceCheckResponse();
        response.setCheckId(checkResult.getId());
        response.setRosterId(checkResult.getRosterId());
        response.setStatus(checkResult.getStatus());
        response.setSummary(checkResult.getSummary());
        response.setTimestamp(checkResult.getTimestamp());

        response.setViolations(violationDetails.stream()
                .map(this::mapToViolationDto)
                .collect(Collectors.toList()));

        response.setWarnings(validationResult.getWarnings().stream()
                .map(this::mapToWarningDto)
                .collect(Collectors.toList()));

        return response;
    }

    private ViolationDto mapToViolationDto(ComplianceViolationDetail detail) {
        ViolationDto dto = new ViolationDto();
        dto.setViolationId(detail.getId());
        dto.setSeverity(detail.getSeverity());
        dto.setRuleReference(detail.getRuleReference());
        dto.setDescription(detail.getDescription());
        dto.setTimestamp(detail.getTimestamp());

        if (detail.getAffectedAssignmentIds() != null && !detail.getAffectedAssignmentIds().isEmpty()) {
            List<Long> assignmentIds = new ArrayList<>();
            for (String id : detail.getAffectedAssignmentIds().split(",")) {
                try {
                    assignmentIds.add(Long.parseLong(id.trim()));
                } catch (NumberFormatException e) {
                    log.warn("Invalid assignment ID in affected_assignment_ids: {}", id);
                }
            }
            dto.setAffectedAssignments(assignmentIds);
        }

        return dto;
    }

    private WarningDto mapToWarningDto(ComplianceResult.Warning warning) {
        WarningDto dto = new WarningDto();
        dto.setWarningId(System.currentTimeMillis());
        dto.setRuleReference(warning.getRuleReference());
        dto.setDescription(warning.getDescription());
        return dto;
    }
}