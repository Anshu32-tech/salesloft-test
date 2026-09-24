package com.vis.service;

import com.vis.dto.*;
import com.vis.exception.AgentOutputValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiOutputTranslatorService {

    @SuppressWarnings("unchecked")
    public RosterGenerationResponse translateOutput(LangGraphAgentResponse agentResponse, String correlationId) {
        log.debug("Translating LangGraph agent output [correlationId: {}]", correlationId);

        try {
            Map<String, Object> result = agentResponse.getResult();

            if (result == null) {
                throw new AgentOutputValidationException("Agent response result is null", correlationId);
            }

            RosterGenerationResponse response = new RosterGenerationResponse();

            List<AssignmentSummary> assignments = translateAssignments(
                    (List<Map<String, Object>>) result.get("proposed_assignments"), correlationId);
            response.setGeneratedAssignments(assignments);

            List<UnfilledShiftSummary> unfilledShifts = translateUnfilledShifts(
                    (List<Map<String, Object>>) result.get("unfilled_shifts"), correlationId);
            response.setUnfilledShifts(unfilledShifts);

            List<ComplianceIssueSummary> complianceIssues = translateComplianceIssues(
                    (List<Map<String, Object>>) result.get("compliance_risks"), correlationId);
            response.setComplianceIssues(complianceIssues);

            response.setOptimizationNotes((List<String>) result.getOrDefault("optimization_notes", Collections.emptyList()));
            response.setUnresolvedWarnings((List<String>) result.getOrDefault("unresolved_warnings", Collections.emptyList()));
            response.setRationaleAgent1((String) result.getOrDefault("rationale_agent1", ""));
            response.setRationaleAgent2((String) result.getOrDefault("rationale_agent2", ""));

            log.debug("Agent output translated: {} assignments, {} unfilled shifts, {} compliance issues [correlationId: {}]",
                    assignments.size(), unfilledShifts.size(), complianceIssues.size(), correlationId);

            return response;

        } catch (ClassCastException | NullPointerException e) {
            log.error("Agent output schema validation failed [correlationId: {}]: {}", correlationId, e.getMessage());
            throw new AgentOutputValidationException(
                    "Agent output does not match expected schema: " + e.getMessage(),
                    correlationId,
                    e);
        }
    }

    @SuppressWarnings("unchecked")
    private List<AssignmentSummary> translateAssignments(List<Map<String, Object>> proposedAssignments, String correlationId) {
        if (proposedAssignments == null) {
            return Collections.emptyList();
        }

        return proposedAssignments.stream()
                .map(assignment -> {
                    AssignmentSummary summary = new AssignmentSummary();
                    summary.setStaffId(getLongValue(assignment.get("staff_id")));
                    summary.setShiftId(getLongValue(assignment.get("shift_id")));
                    summary.setDate(LocalDate.parse((String) assignment.get("date")));
                    summary.setStartTime(LocalTime.parse((String) assignment.get("start_time")));
                    summary.setEndTime(LocalTime.parse((String) assignment.get("end_time")));
                    return summary;
                })
                .collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    private List<UnfilledShiftSummary> translateUnfilledShifts(List<Map<String, Object>> unfilledShifts, String correlationId) {
        if (unfilledShifts == null) {
            return Collections.emptyList();
        }

        return unfilledShifts.stream()
                .map(shift -> {
                    UnfilledShiftSummary summary = new UnfilledShiftSummary();
                    summary.setShiftId(getLongValue(shift.get("shift_id")));
                    summary.setDate(LocalDate.parse((String) shift.get("date")));
                    summary.setReason((String) shift.get("reason"));
                    return summary;
                })
                .collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    private List<ComplianceIssueSummary> translateComplianceIssues(List<Map<String, Object>> complianceRisks, String correlationId) {
        if (complianceRisks == null) {
            return Collections.emptyList();
        }

        return complianceRisks.stream()
                .map(risk -> {
                    ComplianceIssueSummary summary = new ComplianceIssueSummary();
                    summary.setType((String) risk.get("type"));
                    summary.setSeverity((String) risk.get("severity"));
                    summary.setDescription((String) risk.get("description"));
                    
                    List<Object> affectedStaffIds = (List<Object>) risk.get("affected_staff_ids");
                    if (affectedStaffIds != null) {
                        summary.setAffectedStaffIds(affectedStaffIds.stream()
                                .map(this::getLongValue)
                                .collect(Collectors.toList()));
                    } else {
                        summary.setAffectedStaffIds(Collections.emptyList());
                    }
                    return summary;
                })
                .collect(Collectors.toList());
    }

    private Long getLongValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        } else if (value instanceof Long) {
            return (Long) value;
        } else if (value instanceof String) {
            return Long.parseLong((String) value);
        }
        throw new IllegalArgumentException("Cannot convert " + value + " to Long");
    }
}