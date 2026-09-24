package com.vis.app.dto;

public class AssignmentDTO {

    private Integer assignmentId;
    private Integer staffId;
    private Integer shiftId;
    private String day;
    private String startTime;
    private String endTime;
    private String role;

    public AssignmentDTO() {
    }

    public AssignmentDTO(Integer assignmentId, Integer staffId, Integer shiftId,
                        String day, String startTime, String endTime, String role) {
        this.assignmentId = assignmentId;
        this.staffId = staffId;
        this.shiftId = shiftId;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.role = role;
    }

    public Integer getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Integer assignmentId) {
        this.assignmentId = assignmentId;
    }

    public Integer getStaffId() {
        return staffId;
    }

    public void setStaffId(Integer staffId) {
        this.staffId = staffId;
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
}