package com.vis.dto;

import lombok.Data;

@Data
public class AssignmentResponse {

    private Long assignmentId;
    private Long staffId;
    private Long shiftTemplateId;
    private String dayOfWeek;
    private String startTime;
    private String endTime;
}
