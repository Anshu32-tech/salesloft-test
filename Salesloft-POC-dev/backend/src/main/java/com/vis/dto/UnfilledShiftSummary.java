package com.vis.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UnfilledShiftSummary {

    private Long shiftId;
    private LocalDate date;
    private String reason;
}