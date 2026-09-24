package com.vis.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class HolidayCreateRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Date is required")
    private LocalDate date;

    @JsonProperty("effective_from")
    @NotNull(message = "Effective from date is required")
    private LocalDate effectiveFrom;

    @JsonProperty("effective_to")
    private LocalDate effectiveTo;

    @NotBlank(message = "Region is required")
    private String region;

    @JsonProperty("facility_id")
    @NotNull(message = "Facility ID is required")
    private Long facilityId;
}