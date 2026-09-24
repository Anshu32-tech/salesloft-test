package com.vis.app.dto;

public class UnfilledShiftDTO {

    private Integer shiftId;
    private String day;
    private String startTime;
    private String endTime;
    private String role;
    private String reason;

    public UnfilledShiftDTO() {
    }

    public UnfilledShiftDTO(Integer shiftId, String day, String startTime,
                           String endTime, String role, String reason) {
        this.shiftId = shiftId;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.role = role;
        this.reason = reason;
    }

    public Integer getShiftId() {
        return shiftId;
    }

    public void setShiftId(Integer shiftId) {
        this.shiftId = shiftId;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}