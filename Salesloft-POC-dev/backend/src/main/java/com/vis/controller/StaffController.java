package com.vis.controller;

import com.vis.dto.StaffCreateRequest;
import com.vis.dto.StaffDeactivateResponse;
import com.vis.dto.StaffListResponse;
import com.vis.dto.StaffQueryParams;
import com.vis.dto.StaffResponse;
import com.vis.dto.StaffUpdateRequest;
import com.vis.security.SecurityContextHelper;
import com.vis.service.StaffService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;
    private final SecurityContextHelper securityContextHelper;

    @PostMapping
    public ResponseEntity<StaffResponse> createStaff(
            @Valid @RequestBody StaffCreateRequest request,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId,
            @RequestHeader("Authorization") String authHeader) {
        
        String requestId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        log.info("Received request to create staff member [correlationId: {}]", requestId);
        
        Long managerUserId = securityContextHelper.extractUserIdFromToken(authHeader, requestId);
        
        StaffResponse response = staffService.createStaff(request, managerUserId);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<StaffListResponse> listStaff(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId,
            @RequestHeader("Authorization") String authHeader) {
        
        String requestId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        log.info("Received request to list staff members [correlationId: {}]", requestId);
        
        Long managerUserId = securityContextHelper.extractUserIdFromToken(authHeader, requestId);
        
        StaffQueryParams queryParams = new StaffQueryParams();
        queryParams.setStatus(status);
        queryParams.setSearch(search);
        queryParams.setPage(page);
        queryParams.setSize(size);
        
        StaffListResponse response = staffService.listStaff(managerUserId, queryParams);
        
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StaffResponse> updateStaff(
            @PathVariable Long id,
            @Valid @RequestBody StaffUpdateRequest request,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId,
            @RequestHeader("Authorization") String authHeader) {
        
        String requestId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        log.info("Received request to update staff member id: {} [correlationId: {}]", id, requestId);
        
        Long managerUserId = securityContextHelper.extractUserIdFromToken(authHeader, requestId);
        
        StaffResponse response = staffService.updateStaff(id, managerUserId, request);
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<StaffDeactivateResponse> deactivateStaff(
            @PathVariable Long id,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId,
            @RequestHeader("Authorization") String authHeader) {
        
        String requestId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        log.info("Received request to deactivate staff member id: {} [correlationId: {}]", id, requestId);
        
        Long managerUserId = securityContextHelper.extractUserIdFromToken(authHeader, requestId);
        
        StaffDeactivateResponse response = staffService.deactivateStaff(id, managerUserId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StaffResponse> getStaffById(
            @PathVariable Long id,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId,
            @RequestHeader("Authorization") String authHeader) {
        
        String requestId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        log.info("Received request to retrieve staff member id: {} [correlationId: {}]", id, requestId);
        
        Long managerUserId = securityContextHelper.extractUserIdFromToken(authHeader, requestId);
        
        StaffResponse response = staffService.getStaffById(id, managerUserId);
        
        return ResponseEntity.ok(response);
    }
}