package com.vis.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AssignmentSummary {

    private Long staffId;
    private Long shiftId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
}