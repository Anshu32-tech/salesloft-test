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
public class ViolationDto {

    private Long violationId;
    private String severity;
    private String ruleReference;
    private String description;
    private List<Long> affectedAssignments = new ArrayList<>();
    private Instant timestamp;
}