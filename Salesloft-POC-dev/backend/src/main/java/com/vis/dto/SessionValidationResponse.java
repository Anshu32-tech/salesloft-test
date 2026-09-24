package com.vis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionValidationResponse {
    private Long userId;
    private String username;
    private String role;
    private FacilityScopeResponse facilityScope;
    private Boolean sessionValid;
    private String expiresAt;
}