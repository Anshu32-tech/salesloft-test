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
public class RosterDetailResponse {

    private Long rosterId;
    private LocalDate weekStartDate;
    private Long facilityId;
    private List<GeneratedShiftDto> generatedShifts;
    private List<AiSuggestionDto> aiSuggestions;
    private List<ComplianceIssueDto> complianceIssues;
    private List<HolidayWarningDto> holidayWarnings;
    private Instant generatedAt;
    private String status;
}