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
public class StaffDeactivateResponse {

    private String message;
    private Long staffId;
    private Instant deactivatedAt;
    private Boolean historicalDataRetained;
}