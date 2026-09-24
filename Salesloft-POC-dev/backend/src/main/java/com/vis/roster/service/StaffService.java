package com.vis.roster.service;

import com.vis.roster.dto.DeleteResponse;
import com.vis.roster.dto.StaffDTO;
import com.vis.roster.dto.StaffListResponse;
import com.vis.roster.exception.StaffConflictException;
import com.vis.roster.exception.StaffNotFoundException;
import com.vis.roster.model.Staff;
import com.vis.roster.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service("rosterStaffService")
@RequiredArgsConstructor
public class StaffService {

    private final StaffRepository staffRepository;

    @Transactional(readOnly = true)
    public StaffListResponse getAllActiveStaff() {
        List<Staff> activeStaff = staffRepository.findAllActiveStaff();
        List<StaffDTO> staffDTOs = activeStaff.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new StaffListResponse(staffDTOs);
    }

    @Transactional
    public StaffDTO createStaff(StaffDTO staffDTO) {
        validateStaffDTO(staffDTO);
        
        Staff staff = new Staff();
        staff.setName(staffDTO.getName());
        staff.setContact(staffDTO.getContact());
        staff.setRole(staffDTO.getRole());
        staff.setEmploymentStatus(staffDTO.getEmploymentStatus());
        staff.setCreatedAt(LocalDateTime.now());
        staff.setUpdatedAt(LocalDateTime.now());

        Staff saved = staffRepository.save(staff);
        return convertToDTO(saved);
    }

    @Transactional
    public StaffDTO updateStaff(Long id, StaffDTO staffDTO) {
        validateStaffDTO(staffDTO);
        
        Staff staff = staffRepository.findById(id)
                .orElseThrow(() -> new StaffNotFoundException("Staff member not found with id: " + id));

        if (staff.getDeletedAt() != null) {
            throw new StaffNotFoundException("Staff member not found with id: " + id);
        }

        staff.setName(staffDTO.getName());
        staff.setContact(staffDTO.getContact());
        staff.setRole(staffDTO.getRole());
        staff.setEmploymentStatus(staffDTO.getEmploymentStatus());
        staff.setUpdatedAt(LocalDateTime.now());

        Staff updated = staffRepository.save(staff);
        return convertToDTO(updated);
    }

    @Transactional
    public DeleteResponse deleteStaff(Long id) {
        Staff staff = staffRepository.findById(id)
                .orElseThrow(() -> new StaffNotFoundException("Staff member not found with id: " + id));

        if (staff.getDeletedAt() != null) {
            throw new StaffNotFoundException("Staff member not found with id: " + id);
        }

        // Check for dependencies that would prevent deletion
        if (hasActiveRosterAssignments(staff)) {
            throw new StaffConflictException(
                    "Cannot delete staff member with active roster assignments. " +
                    "Please remove or reassign active assignments first.");
        }

        // Perform soft delete
        staff.setDeletedAt(LocalDateTime.now());
        staffRepository.save(staff);

        return new DeleteResponse("Staff member deleted successfully", id);
    }

    private boolean hasActiveRosterAssignments(Staff staff) {
        // Placeholder for business rule check
        // In production, this would query roster assignments table
        // to check if staff has any future/active assignments
        return false;
    }

    private void validateStaffDTO(StaffDTO staffDTO) {
        // Additional business validation beyond @Valid annotations
        if (staffDTO.getEmploymentStatus() != null) {
            String status = staffDTO.getEmploymentStatus().toUpperCase();
            // Note: Exact employment_status values are "To Be Defined" per ticket
            // This validation should be updated once values are confirmed
            if (!isValidEmploymentStatus(status)) {
                throw new IllegalArgumentException(
                        "Invalid employment_status value. Allowed values are to be defined.");
            }
        }
    }

    private boolean isValidEmploymentStatus(String status) {
        // Placeholder validation - update with actual allowed values
        // Common values might be: FULL_TIME, PART_TIME, CONTRACT, CASUAL
        return true; // Permissive until values are defined
    }

    private StaffDTO convertToDTO(Staff staff) {
        StaffDTO dto = new StaffDTO();
        dto.setId(staff.getId());
        dto.setName(staff.getName());
        dto.setContact(staff.getContact());
        dto.setRole(staff.getRole());
        dto.setEmploymentStatus(staff.getEmploymentStatus());
        dto.setCreatedAt(staff.getCreatedAt());
        dto.setUpdatedAt(staff.getUpdatedAt());
        return dto;
    }
}