package com.vis.roster;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vis.roster.controller.StaffController;
import com.vis.roster.dto.StaffDTO;
import com.vis.roster.dto.StaffListResponse;
import com.vis.roster.dto.DeleteResponse;
import com.vis.roster.exception.StaffNotFoundException;
import com.vis.roster.exception.StaffConflictException;
import com.vis.roster.service.StaffService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @WebMvcTest does not pick up @Configuration classes, so without this import the slice ran on Boot's
// default security: authenticated-only, no role rules. Every role got 200 and getAllStaff_wrongRole_returns403
// could not fail for the right reason.
@WebMvcTest(StaffController.class)
@Import(com.vis.config.SecurityConfig.class)
class AppTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StaffService staffService;

    // SecurityConfig pulls in JwtAuthenticationFilter, whose repositories aren't part of a
    // @WebMvcTest slice. Mock them so the security chain still builds for @WithMockUser.
    @MockitoBean
    private com.vis.repository.UserRepository userRepository;

    @MockitoBean
    private com.vis.repository.RoleMappingRepository roleMappingRepository;

    private StaffDTO testStaffDTO;
    private StaffListResponse testStaffListResponse;

    @BeforeEach
    void setUp() {
        testStaffDTO = new StaffDTO();
        testStaffDTO.setId(1L);
        testStaffDTO.setName("John Doe");
        testStaffDTO.setContact("john.doe@example.com");
        testStaffDTO.setRole("Nurse");
        testStaffDTO.setEmploymentStatus("FULL_TIME");
        testStaffDTO.setCreatedAt(LocalDateTime.now());
        testStaffDTO.setUpdatedAt(LocalDateTime.now());

        testStaffListResponse = new StaffListResponse(Arrays.asList(testStaffDTO));
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void getAllStaff_validRequest_returns200() throws Exception {
        when(staffService.getAllActiveStaff()).thenReturn(testStaffListResponse);

        mockMvc.perform(get("/api/staff")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.staff").isArray())
                .andExpect(jsonPath("$.staff[0].id").value(1))
                .andExpect(jsonPath("$.staff[0].name").value("John Doe"));
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void getAllStaff_emptyList_returns200() throws Exception {
        when(staffService.getAllActiveStaff()).thenReturn(new StaffListResponse(Collections.emptyList()));

        mockMvc.perform(get("/api/staff")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.staff").isArray())
                .andExpect(jsonPath("$.staff").isEmpty());
    }

    @Test
    void getAllStaff_noAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/staff")
                .with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "GROUND_STAFF")
    void getAllStaff_wrongRole_returns403() throws Exception {
        mockMvc.perform(get("/api/staff")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void createStaff_validData_returns201() throws Exception {
        StaffDTO inputDTO = new StaffDTO();
        inputDTO.setName("Jane Smith");
        inputDTO.setContact("jane.smith@example.com");
        inputDTO.setRole("Doctor");
        inputDTO.setEmploymentStatus("PART_TIME");

        StaffDTO createdDTO = new StaffDTO();
        createdDTO.setId(2L);
        createdDTO.setName("Jane Smith");
        createdDTO.setContact("jane.smith@example.com");
        createdDTO.setRole("Doctor");
        createdDTO.setEmploymentStatus("PART_TIME");
        createdDTO.setCreatedAt(LocalDateTime.now());
        createdDTO.setUpdatedAt(LocalDateTime.now());

        when(staffService.createStaff(any(StaffDTO.class))).thenReturn(createdDTO);

        mockMvc.perform(post("/api/staff")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Jane Smith"))
                .andExpect(jsonPath("$.created_at").exists());
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void createStaff_missingName_returns400() throws Exception {
        StaffDTO inputDTO = new StaffDTO();
        inputDTO.setContact("test@example.com");
        inputDTO.setRole("Nurse");
        inputDTO.setEmploymentStatus("FULL_TIME");

        mockMvc.perform(post("/api/staff")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void createStaff_missingContact_returns400() throws Exception {
        StaffDTO inputDTO = new StaffDTO();
        inputDTO.setName("John Doe");
        inputDTO.setRole("Nurse");
        inputDTO.setEmploymentStatus("FULL_TIME");

        mockMvc.perform(post("/api/staff")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.contact").exists());
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void createStaff_invalidEmploymentStatus_returns422() throws Exception {
        StaffDTO inputDTO = new StaffDTO();
        inputDTO.setName("John Doe");
        inputDTO.setContact("john@example.com");
        inputDTO.setRole("Nurse");
        inputDTO.setEmploymentStatus("INVALID_STATUS");

        when(staffService.createStaff(any(StaffDTO.class)))
                .thenThrow(new IllegalArgumentException("Invalid employment_status value"));

        mockMvc.perform(post("/api/staff")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("Invalid employment_status value"));
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void updateStaff_validData_returns200() throws Exception {
        StaffDTO inputDTO = new StaffDTO();
        inputDTO.setName("John Updated");
        inputDTO.setContact("john.updated@example.com");
        inputDTO.setRole("Senior Nurse");
        inputDTO.setEmploymentStatus("FULL_TIME");

        StaffDTO updatedDTO = new StaffDTO();
        updatedDTO.setId(1L);
        updatedDTO.setName("John Updated");
        updatedDTO.setContact("john.updated@example.com");
        updatedDTO.setRole("Senior Nurse");
        updatedDTO.setEmploymentStatus("FULL_TIME");
        updatedDTO.setCreatedAt(LocalDateTime.now().minusDays(1));
        updatedDTO.setUpdatedAt(LocalDateTime.now());

        when(staffService.updateStaff(eq(1L), any(StaffDTO.class))).thenReturn(updatedDTO);

        mockMvc.perform(put("/api/staff/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John Updated"))
                .andExpect(jsonPath("$.updated_at").exists());
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void updateStaff_notFound_returns404() throws Exception {
        StaffDTO inputDTO = new StaffDTO();
        inputDTO.setName("John Doe");
        inputDTO.setContact("john@example.com");
        inputDTO.setRole("Nurse");
        inputDTO.setEmploymentStatus("FULL_TIME");

        when(staffService.updateStaff(eq(999L), any(StaffDTO.class)))
                .thenThrow(new StaffNotFoundException("Staff member not found with id: 999"));

        mockMvc.perform(put("/api/staff/999")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Staff member not found with id: 999"));
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void updateStaff_missingRole_returns400() throws Exception {
        StaffDTO inputDTO = new StaffDTO();
        inputDTO.setName("John Doe");
        inputDTO.setContact("john@example.com");
        inputDTO.setEmploymentStatus("FULL_TIME");

        mockMvc.perform(put("/api/staff/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.role").exists());
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void deleteStaff_validId_returns200() throws Exception {
        DeleteResponse deleteResponse = new DeleteResponse("Staff member deleted successfully", 1L);

        when(staffService.deleteStaff(1L)).thenReturn(deleteResponse);

        mockMvc.perform(delete("/api/staff/1")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Staff member deleted successfully"))
                .andExpect(jsonPath("$.deleted_id").value(1));
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void deleteStaff_notFound_returns404() throws Exception {
        when(staffService.deleteStaff(999L))
                .thenThrow(new StaffNotFoundException("Staff member not found with id: 999"));

        mockMvc.perform(delete("/api/staff/999")
                .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Staff member not found with id: 999"));
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void deleteStaff_conflict_returns409() throws Exception {
        when(staffService.deleteStaff(1L))
                .thenThrow(new StaffConflictException("Cannot delete staff member with active roster assignments"));

        mockMvc.perform(delete("/api/staff/1")
                .with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Cannot delete staff member with active roster assignments"));
    }

    @Test
    @WithMockUser(roles = "FACILITY_MANAGER")
    void createStaff_serviceException_returns500() throws Exception {
        StaffDTO inputDTO = new StaffDTO();
        inputDTO.setName("John Doe");
        inputDTO.setContact("john@example.com");
        inputDTO.setRole("Nurse");
        inputDTO.setEmploymentStatus("FULL_TIME");

        when(staffService.createStaff(any(StaffDTO.class)))
                .thenThrow(new RuntimeException("Database connection failed"));

        mockMvc.perform(post("/api/staff")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Internal Server Error"));
    }
}
