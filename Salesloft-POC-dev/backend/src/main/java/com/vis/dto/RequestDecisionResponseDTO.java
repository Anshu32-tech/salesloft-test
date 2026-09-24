package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestDecisionResponseDTO {
    private Long requestId;
    private String status;
    private Long approvedByManagerId;
    private Long rejectedByManagerId;
    private Instant approvedAt;
    private Instant rejectedAt;
    private String decisionNotes;
    private Boolean shiftUpdateApplied;
}