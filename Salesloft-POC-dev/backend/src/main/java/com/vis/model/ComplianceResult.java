package com.vis.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceResult {

    private String status;
    private String summary;
    private List<Violation> violations = new ArrayList<>();
    private List<Warning> warnings = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Violation {
        private String severity;
        private String ruleReference;
        private String description;
        private List<Long> affectedAssignmentIds = new ArrayList<>();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Warning {
        private String ruleReference;
        private String description;
    }
}