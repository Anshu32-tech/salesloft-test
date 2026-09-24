package com.vis.dto;

import lombok.Data;

import java.util.List;

@Data
public class RosterResponse {

    private Long rosterId;
    private String weekIdentifier;
    private Long facilityId;
    private String status;
    private Integer version;
    private List<AssignmentResponse> assignments;
    private String createdAt;
    private String updatedAt;
    private Long lastModifiedBy;
}
