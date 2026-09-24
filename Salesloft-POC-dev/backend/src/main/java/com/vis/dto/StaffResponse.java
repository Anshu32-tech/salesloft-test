package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffResponse {

    private Long id;
    private String name;
    private String contact;
    private String role;
    private String employmentStatus;
    private Long facilityId;
    private Instant createdAt;
    private Instant updatedAt;
    private Boolean schedulingEligible;
}