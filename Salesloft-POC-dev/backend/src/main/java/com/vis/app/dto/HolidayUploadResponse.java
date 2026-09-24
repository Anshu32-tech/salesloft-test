package com.vis.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class HolidayUploadResponse {

    @JsonProperty("uploaded_count")
    private Integer uploadedCount;

    @JsonProperty("failed_count")
    private Integer failedCount;

    private List<UploadError> errors;
}