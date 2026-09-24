package com.vis.dto;

import jakarta.validation.Valid;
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
public class RosterGenerationRequest {

    private LocalDate weekStartDate;
    private LocalDate targetWeekStart;
    private LocalDate targetWeekEnd;

    @NotNull(message = "Facility ID is required")
    private Long facilityId;

    @Valid
    private List<StaffAvailabilityDto> staffAvailability;

    @Valid
    private LaborLawConstraintsDto laborLawConstraints;

    private Object managerConstraints;

    @Valid
    private List<RegionalHolidayDto> regionalHolidays;

    public LocalDate getTargetWeekStart() {
        return targetWeekStart != null ? targetWeekStart : weekStartDate;
    }

    public Object getManagerConstraints() {
        return managerConstraints != null ? managerConstraints : laborLawConstraints;
    }
}