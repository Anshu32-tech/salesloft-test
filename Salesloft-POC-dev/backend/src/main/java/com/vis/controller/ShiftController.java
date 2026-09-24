package com.vis.controller;

import com.vis.dto.CreateShiftRequest;
import com.vis.dto.ShiftListResponse;
import com.vis.dto.ShiftResponse;
import com.vis.dto.UpdateShiftRequest;
import com.vis.service.ShiftService;
import com.vis.security.SecurityContextHelper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;


@Slf4j
@RestController
@RequestMapping("/api/v1/shifts")
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService shiftService;
    private final SecurityContextHelper securityContextHelper;

    @PostMapping
    public ResponseEntity<ShiftResponse> createShift(
            @Valid @RequestBody CreateShiftRequest request,
            @RequestHeader("Authorization") String authHeader) {
        
        log.info("POST /api/v1/shifts - Creating new shift assignment");
        
        Long managerUserId = securityContextHelper.extractUserIdFromToken(authHeader);
        ShiftResponse response = shiftService.createShift(request, managerUserId);
        
        log.info("Shift assignment created with id: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShiftResponse> updateShift(
            @PathVariable Long id,
            @Valid @RequestBody UpdateShiftRequest request,
            @RequestHeader("Authorization") String authHeader) {
        
        log.info("PUT /api/v1/shifts/{} - Updating shift assignment", id);
        
        Long managerUserId = securityContextHelper.extractUserIdFromToken(authHeader);
        ShiftResponse response = shiftService.updateShift(id, request, managerUserId);
        
        log.info("Shift assignment {} updated successfully", id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteShift(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        
        log.info("DELETE /api/v1/shifts/{} - Deleting shift assignment", id);
        
        Long managerUserId = securityContextHelper.extractUserIdFromToken(authHeader);
        shiftService.deleteShift(id, managerUserId);
        
        log.info("Shift assignment {} deleted successfully", id);
        return ResponseEntity.ok(Map.of(
                "message", "Shift assignment deleted successfully",
                "deletedId", id
        ));
    }

    @GetMapping
    public ResponseEntity<ShiftListResponse> listShifts(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekEnd,
            @RequestParam(required = false) Long facilityId,
            @RequestHeader("Authorization") String authHeader) {
        
        log.info("GET /api/v1/shifts - Listing shifts for week {} to {}", weekStart, weekEnd);
        
        Long managerUserId = securityContextHelper.extractUserIdFromToken(authHeader);
        ShiftListResponse response = shiftService.listShifts(weekStart, weekEnd, facilityId, managerUserId);
        
        log.info("Retrieved {} shift assignments", response.getShifts().size());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShiftResponse> getShift(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        
        log.info("GET /api/v1/shifts/{} - Retrieving shift assignment", id);
        
        Long managerUserId = securityContextHelper.extractUserIdFromToken(authHeader);
        ShiftResponse response = shiftService.getShift(id, managerUserId);
        
        log.info("Shift assignment {} retrieved successfully", id);
        return ResponseEntity.ok(response);
    }
}