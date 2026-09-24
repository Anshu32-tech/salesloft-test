package com.vis.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PublishRequest {

    @NotNull(message = "Roster ID is required")
    private Long rosterId;

    @NotNull(message = "Version is required")
    private Integer version;
}
