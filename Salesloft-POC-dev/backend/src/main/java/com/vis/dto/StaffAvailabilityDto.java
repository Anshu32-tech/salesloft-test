package com.vis.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffAvailabilityDto {

    @NotNull(message = "Staff ID is required")
    private Long staffId;

    private List<LocalDate> availableDates;

    private List<LocalDate> unavailableDates;
}