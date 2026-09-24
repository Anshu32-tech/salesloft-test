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
public class ShiftChangeRequestHistoryDto {

    private Long id;
    private Long shiftId;
    private String reason;
    private String status;
    private Instant submittedAt;
    private Instant reviewedAt;
    private Long reviewedBy;
    private ShiftDetailsDto shiftDetails;
}