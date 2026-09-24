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
public class ShiftChangeRequestResponseDto {

    private Long id;
    private Long shiftId;
    private Long staffId;
    private String reason;
    private String status;
    private Instant submittedAt;
    private ShiftDetailsDto shiftDetails;
}