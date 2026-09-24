package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftResponse {

    private Object id;
    private Long staffId;
    private String staffName;
    private Long facilityId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Object weeklyRosterId;
    private Object createdAt;
    private Long createdBy;
    private Object updatedAt;
    private Long updatedBy;
}