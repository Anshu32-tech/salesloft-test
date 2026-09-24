package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RosterComplianceViolationDto {

    private String violationId;
    private String ruleCode;
    private String severity;
    private String message;
    private Long affectedAssignmentId;
    private String affectedDate;
    private String remediationHint;
}
