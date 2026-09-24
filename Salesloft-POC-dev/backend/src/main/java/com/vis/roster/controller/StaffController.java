package com.vis.roster.controller;

import com.vis.roster.dto.DeleteResponse;
import com.vis.roster.dto.StaffDTO;
import com.vis.roster.dto.StaffListResponse;
import com.vis.roster.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController("rosterStaffController")
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @GetMapping
    @PreAuthorize("hasRole('FACILITY_MANAGER')")
    public ResponseEntity<StaffListResponse> getAllStaff() {
        StaffListResponse response = staffService.getAllActiveStaff();
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasRole('FACILITY_MANAGER')")
    public ResponseEntity<StaffDTO> createStaff(@Valid @RequestBody StaffDTO staffDTO) {
        StaffDTO created = staffService.createStaff(staffDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('FACILITY_MANAGER')")
    public ResponseEntity<StaffDTO> updateStaff(
            @PathVariable Long id,
            @Valid @RequestBody StaffDTO staffDTO) {
        StaffDTO updated = staffService.updateStaff(id, staffDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('FACILITY_MANAGER')")
    public ResponseEntity<DeleteResponse> deleteStaff(@PathVariable Long id) {
        DeleteResponse response = staffService.deleteStaff(id);
        return ResponseEntity.ok(response);
    }
}