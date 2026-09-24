package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceCheckRequest {

    @NotNull(message = "Roster ID is required")
    private Long rosterId;

    @NotNull(message = "Facility ID is required")
    private Long facilityId;
}