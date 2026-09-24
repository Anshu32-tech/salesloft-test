package com.vis.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegionalHolidayDto {

    @NotNull(message = "Holiday date is required")
    private LocalDate date;

    @NotNull(message = "Holiday name is required")
    private String name;
}