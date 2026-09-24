package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RosterComplianceResponse {

    private Long rosterId;
    private LocalDate weekStartDate;
    private String overallStatus;
    private boolean publishBlocked;
    private List<RosterComplianceViolationDto> violations;
    private Instant checkedAt;
}
