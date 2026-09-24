package com.vis.app.dto;

public class AiSuggestionSummaryDTO {

    private Integer totalShiftsGenerated;
    private String optimizationNotes;
    private String rationaleSummary;

    public AiSuggestionSummaryDTO() {
    }

    public AiSuggestionSummaryDTO(Integer totalShiftsGenerated, String optimizationNotes, String rationaleSummary) {
        this.totalShiftsGenerated = totalShiftsGenerated;
        this.optimizationNotes = optimizationNotes;
        this.rationaleSummary = rationaleSummary;
    }

    public Integer getTotalShiftsGenerated() {
        return totalShiftsGenerated;
    }

    public void setTotalShiftsGenerated(Integer totalShiftsGenerated) {
        this.totalShiftsGenerated = totalShiftsGenerated;
    }

    public String getOptimizationNotes() {
        return optimizationNotes;
    }

    public void setOptimizationNotes(String optimizationNotes) {
        this.optimizationNotes = optimizationNotes;
    }

    public String getRationaleSummary() {
        return rationaleSummary;
    }

    public void setRationaleSummary(String rationaleSummary) {
        this.rationaleSummary = rationaleSummary;
    }
}