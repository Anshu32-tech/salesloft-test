package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftDetailDTO {

    private String shiftId;
    private String date;
    private String startTime;
    private String endTime;
    private String role;
    private String location;
    private String rosterWeekId;
    private String publishedAt;
    private Map<String, Object> additionalDetails;
}