package com.vis.dto;

import lombok.Data;

import java.util.List;

@Data
public class ComplianceIssueSummary {

    private String type;
    private String severity;
    private String description;
    private List<Long> affectedStaffIds;
}