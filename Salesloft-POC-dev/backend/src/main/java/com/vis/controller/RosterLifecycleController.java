package com.vis.controller;

import com.vis.dto.*;
import com.vis.service.RosterService;
import com.vis.util.SecurityContextHelper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/rosters")
@RequiredArgsConstructor
public class RosterLifecycleController {

    private final RosterService rosterService;
    private final SecurityContextHelper securityContextHelper;

    @GetMapping
    public ResponseEntity<RosterListResponse> listRosters(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        Long facilityId = securityContextHelper.getCurrentUserFacilityId();
        log.info("GET /api/v1/rosters - Listing rosters for facility {} [correlationId: {}]",
                facilityId, correlationId);
        
        RosterListResponse response = rosterService.listRosters(facilityId, correlationId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/week")
    public ResponseEntity<RosterResponse> getRosterByWeek(
            @RequestParam String weekIdentifier,
            @RequestParam Long facilityId,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        Long managerId = securityContextHelper.getCurrentUserId();
        log.info("GET /api/v1/rosters/week - weekIdentifier: {}, facilityId: {}, managerId: {} [correlationId: {}]",
                weekIdentifier, facilityId, managerId, correlationId);
        
        RosterResponse response = rosterService.getRosterByWeek(weekIdentifier, facilityId, managerId, correlationId);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/draft/save")
    public ResponseEntity<RosterResponse> saveDraftRoster(
            @Valid @RequestBody RosterRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        Long managerId = securityContextHelper.getCurrentUserId();
        log.info("POST /api/v1/rosters/draft/save - rosterId: {}, weekIdentifier: {}, facilityId: {}, managerId: {} [correlationId: {}]",
                request.getRosterId(), request.getWeekIdentifier(), request.getFacilityId(), managerId, correlationId);
        
        RosterResponse response = rosterService.saveDraftRoster(request, managerId, correlationId);
        
        HttpStatus status = request.getRosterId() == null ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(response);
    }

    @GetMapping("/{rosterId}/status")
    public ResponseEntity<RosterStatusResponse> getRosterStatus(
            @PathVariable Long rosterId,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        Long managerId = securityContextHelper.getCurrentUserId();
        log.info("GET /api/v1/rosters/{}/status - managerId: {} [correlationId: {}]",
                rosterId, managerId, correlationId);
        
        RosterStatusResponse response = rosterService.getRosterStatus(rosterId, managerId, correlationId);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{rosterId}/publish")
    public ResponseEntity<PublishResponse> publishRoster(
            @PathVariable Long rosterId,
            @Valid @RequestBody PublishRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        Long managerId = securityContextHelper.getCurrentUserId();
        log.info("POST /api/v1/rosters/{}/publish - version: {}, managerId: {} [correlationId: {}]",
                rosterId, request.getVersion(), managerId, correlationId);
        
        PublishResponse response = rosterService.publishRoster(rosterId, request.getVersion(), managerId, correlationId);
        
        return ResponseEntity.ok(response);
    }
}
