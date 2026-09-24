package com.vis.app.dto;

import jakarta.validation.constraints.NotBlank;

public class RosterGenerationRequestDTO {

    @NotBlank(message = "weekStartDate is required")
    private String weekStartDate;

    private Integer facilityId;

    public RosterGenerationRequestDTO() {
    }

    public RosterGenerationRequestDTO(String weekStartDate, Integer facilityId) {
        this.weekStartDate = weekStartDate;
        this.facilityId = facilityId;
    }

    public String getWeekStartDate() {
        return weekStartDate;
    }

    public void setWeekStartDate(String weekStartDate) {
        this.weekStartDate = weekStartDate;
    }

    public Integer getFacilityId() {
        return facilityId;
    }

    public void setFacilityId(Integer facilityId) {
        this.facilityId = facilityId;
    }
}