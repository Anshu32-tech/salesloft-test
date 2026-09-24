package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RosterSummaryDto {

    private Long rosterId;
    private LocalDate weekStartDate;
    private Long facilityId;
    private String facilityName;
    private String status;
    private Instant generatedAt;
    private Integer shiftCount;
}