package com.vis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftChangeRequestCreateDto {

    @NotNull(message = "Shift ID is required")
    private Long shiftId;

    @NotBlank(message = "Reason is required")
    private String reason;

    private String requestedChangeDetails;
}