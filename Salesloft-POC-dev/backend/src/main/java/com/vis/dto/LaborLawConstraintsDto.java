package com.vis.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LaborLawConstraintsDto {

    @NotNull(message = "Max hours per week is required")
    @Positive(message = "Max hours per week must be positive")
    private Integer maxHoursPerWeek;

    @NotNull(message = "Min rest hours between shifts is required")
    @Positive(message = "Min rest hours between shifts must be positive")
    private Integer minRestHoursBetweenShifts;

    @NotNull(message = "Max consecutive days is required")
    @Positive(message = "Max consecutive days must be positive")
    private Integer maxConsecutiveDays;
}