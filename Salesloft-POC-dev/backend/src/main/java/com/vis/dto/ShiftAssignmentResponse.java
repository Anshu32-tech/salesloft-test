package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftAssignmentResponse {

    private Long id;
    private Long staffId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String shiftType;
    private Long facilityId;
    private Instant createdAt;
    private Instant updatedAt;
}