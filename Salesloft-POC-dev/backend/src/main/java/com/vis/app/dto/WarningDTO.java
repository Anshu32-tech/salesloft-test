package com.vis.app.dto;

public class WarningDTO {

    private Integer warningId;
    private String severity;
    private String message;
    private Integer affectedShiftId;
    private Integer affectedStaffId;

    public WarningDTO() {
    }

    public WarningDTO(Integer warningId, String severity, String message,
                     Integer affectedShiftId, Integer affectedStaffId) {
        this.warningId = warningId;
        this.severity = severity;
        this.message = message;
        this.affectedShiftId = affectedShiftId;
        this.affectedStaffId = affectedStaffId;
    }

    public Integer getWarningId() {
        return warningId;
    }

    public void setWarningId(Integer warningId) {
        this.warningId = warningId;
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