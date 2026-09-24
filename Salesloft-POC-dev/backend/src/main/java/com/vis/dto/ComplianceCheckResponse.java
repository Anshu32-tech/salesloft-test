package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceCheckResponse {

    private Long checkId;
    private Long rosterId;
    private String status;
    private String summary;
    private List<ViolationDto> violations = new ArrayList<>();
    private List<WarningDto> warnings = new ArrayList<>();
    private Instant timestamp;
}