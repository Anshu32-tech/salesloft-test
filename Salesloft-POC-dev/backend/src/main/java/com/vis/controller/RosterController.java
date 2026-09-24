package com.vis.controller;

import com.vis.dto.*;
import com.vis.service.RosterOrchestrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Slf4j
@RestController
@RequestMapping("/api/rosters")
@RequiredArgsConstructor
public class RosterController {

    private final RosterOrchestrationService rosterOrchestrationService;

    @PostMapping("/generate")
    public ResponseEntity<RosterGenerationResponse> generateRoster(
            @Valid @RequestBody RosterGenerationRequest request) {
        log.info("POST /api/rosters/generate - Generating roster for facility {} and week {}",
                request.getFacilityId(), request.getWeekStartDate());
        RosterGenerationResponse response = rosterOrchestrationService.generateRoster(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{rosterId}")
    public ResponseEntity<RosterDetailResponse> getRoster(@PathVariable Long rosterId) {
        log.info("GET /api/rosters/{} - Retrieving roster", rosterId);
        RosterDetailResponse response = rosterOrchestrationService.getRosterById(rosterId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<RosterListResponse> getRosters(
            @RequestParam(required = false) Long facilityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStartDate,
            @RequestParam(required = false) String status) {
        log.info("GET /api/rosters - Retrieving rosters with filters");
        RosterListResponse response = rosterOrchestrationService.getRosters(facilityId, weekStartDate, status);
        return ResponseEntity.ok(response);
    }
}