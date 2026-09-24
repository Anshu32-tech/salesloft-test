package com.vis.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class RosterRequest {

    private Long rosterId;

    @NotBlank(message = "Week identifier is required")
    private String weekIdentifier;

    @NotNull(message = "Facility ID is required")
    private Long facilityId;

    private Integer version;

    @NotEmpty(message = "Assignments list cannot be empty")
    @Valid
    private List<AssignmentRequest> assignments;
}
