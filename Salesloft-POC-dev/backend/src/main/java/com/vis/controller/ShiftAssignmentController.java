package com.vis.controller;

import com.vis.dto.*;
import com.vis.service.ShiftAssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/shifts")
@RequiredArgsConstructor
public class ShiftAssignmentController {

    private final ShiftAssignmentService shiftAssignmentService;

    @PostMapping
    public ResponseEntity<ShiftAssignmentResponse> createShift(@Valid @RequestBody ShiftAssignmentRequest request) {
        log.info("POST /api/shifts - Creating shift for staff {}", request.getStaffId());
        ShiftAssignmentResponse response = shiftAssignmentService.createShift(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShiftAssignmentResponse> updateShift(
            @PathVariable Long id,
            @Valid @RequestBody ShiftAssignmentRequest request) {
        log.info("PUT /api/shifts/{} - Updating shift", id);
        ShiftAssignmentResponse response = shiftAssignmentService.updateShift(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteShift(@PathVariable Long id) {
        log.info("DELETE /api/shifts/{} - Deleting shift", id);
        shiftAssignmentService.deleteShift(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Shift deleted successfully");
        response.put("deletedShiftId", id);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShiftDetailResponse> getShift(@PathVariable Long id) {
        log.info("GET /api/shifts/{} - Retrieving shift", id);
        ShiftDetailResponse response = shiftAssignmentService.getShiftById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ShiftListResponse> getShifts(
            @RequestParam(required = false) Long facilityId,
            @RequestParam(required = false) Long staffId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("GET /api/shifts - Retrieving shifts with filters");
        ShiftListResponse response = shiftAssignmentService.getShifts(facilityId, staffId, startDate, endDate);
        return ResponseEntity.ok(response);
    }
}