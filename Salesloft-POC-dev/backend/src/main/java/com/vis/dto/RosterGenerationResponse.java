package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RosterGenerationResponse {

    private Long rosterId;
    private LocalDate weekStartDate;
    private Long facilityId;
    private String correlationId;
    private List<GeneratedShiftDto> generatedShifts;
    private List<AssignmentSummary> generatedAssignments;
    private List<UnfilledShiftSummary> unfilledShifts;
    private List<AiSuggestionDto> aiSuggestions;
    private List<?> complianceIssues;
    private List<HolidayWarningDto> holidayWarnings;
    private List<String> optimizationNotes;
    private List<String> unresolvedWarnings;
    private String rationaleAgent1;
    private String rationaleAgent2;
    private Instant generatedAt;
    private String status;

    public void setCorrelationId(Object correlationId) {
        this.correlationId = correlationId != null ? correlationId.toString() : null;
    }
}