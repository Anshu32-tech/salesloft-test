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
public class PendingShiftRequestDTO {
    private Long requestId;
    private String status;
    private Long requesterStaffId;
    private String requesterName;
    private Long shiftId;
    private String shiftDate;
    private String shiftStartTime;
    private String shiftEndTime;
    private String requestType;
    private String requestNotes;
    private Instant submittedAt;
}