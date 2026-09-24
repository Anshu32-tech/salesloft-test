package com.vis.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffUpdateRequest {

    @NotBlank(message = "Name is required and cannot be blank")
    private String name;

    @NotBlank(message = "Contact is required and cannot be blank")
    private String contact;

    @NotBlank(message = "Role is required and cannot be blank")
    private String role;

    @NotBlank(message = "Employment status is required and cannot be blank")
    private String employmentStatus;
}