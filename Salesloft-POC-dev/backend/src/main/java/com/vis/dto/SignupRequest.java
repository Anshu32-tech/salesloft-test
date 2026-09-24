package com.vis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 100, message = "Username must be between 3 and 100 characters")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @NotBlank(message = "Role is required")
    private String role;

    @NotNull(message = "Facility ID is required")
    @Positive(message = "Facility ID must be positive")
    private Long facilityId;

    @NotBlank(message = "Facility name is required")
    @Size(max = 200, message = "Facility name must be at most 200 characters")
    private String facilityName;

    /**
     * Optional id of the staff record this account represents. Supplied when a staff member
     * created through the manager portal registers, so their schedule resolves to the right
     * person instead of relying on a name match.
     */
    @Positive(message = "Staff ID must be positive")
    private Long staffId;
}
