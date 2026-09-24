package com.vis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateShiftRequestRequest {
    
    @NotBlank(message = "Request type is required")
    private String requestType;
    
    @NotBlank(message = "Requested date is required")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Date must be in ISO 8601 format (YYYY-MM-DD)")
    private String requestedDate;
    
    private String reason;
}