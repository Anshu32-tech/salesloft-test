package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftRequestDto {
    private Long requestId;
    private Long userId;
    private String requestType;
    private String requestedDate;
    private String status;
    private String createdAt;
    private Long facilityId;
}