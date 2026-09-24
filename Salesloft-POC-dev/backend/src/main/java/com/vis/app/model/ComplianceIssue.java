package com.vis.app.model;

import java.time.LocalDateTime;

public class ComplianceIssue {

    private Long issueId;

    private Long rosterId;

    private String severity;

    private String message;

    private LocalDateTime detectedAt;

    private String generationId;

    private Integer affectedShiftId;

    private Integer affectedStaffId;

    public ComplianceIssue() {
    }

    public Long getIssueId() {
        return issueId;
    }

    public void setIssueId(Long issueId) {
        this.issueId = issueId;
    }

    public Long getRosterId() {
        return rosterId;
    }

    public void setRosterId(Long rosterId) {
        this.rosterId = rosterId;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getDetectedAt() {
        return detectedAt;
    }

    public void setDetectedAt(LocalDateTime detectedAt) {
        this.detectedAt = detectedAt;
    }

    public String getGenerationId() {
        return generationId;
    }

    public void setGenerationId(String generationId) {
        this.generationId = generationId;
    }

    public Integer getAffectedShiftId() {
        return affectedShiftId;
    }

    public void setAffectedShiftId(Integer affectedShiftId) {
        this.affectedShiftId = affectedShiftId;
    }

    public Integer getAffectedStaffId() {
        return affectedStaffId;
    }

    public void setAffectedStaffId(Integer affectedStaffId) {
        this.affectedStaffId = affectedStaffId;
    }
}