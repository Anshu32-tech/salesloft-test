package com.vis.controller;

import com.vis.dto.ComplianceCheckRequest;
import com.vis.dto.ComplianceCheckResponse;
import com.vis.dto.ViolationDetailsResponse;
import com.vis.service.ComplianceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/compliance")
@RequiredArgsConstructor
public class ComplianceController {

    private final ComplianceService complianceService;

    @PostMapping("/check")
    public ResponseEntity<ComplianceCheckResponse> checkCompliance(
            @Valid @RequestBody ComplianceCheckRequest request,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {

        if (correlationId == null) {
            correlationId = UUID.randomUUID().toString();
        }

        log.info("POST /api/compliance/check - rosterId: {}, facilityId: {} [correlationId: {}]",
                request.getRosterId(), request.getFacilityId(), correlationId);

        ComplianceCheckResponse response = complianceService.checkCompliance(
                request.getRosterId(),
                request.getFacilityId(),
                correlationId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/violations/{rosterId}")
    public ResponseEntity<ViolationDetailsResponse> getViolations(
            @PathVariable Long rosterId,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {

        if (correlationId == null) {
            correlationId = UUID.randomUUID().toString();
        }

        log.info("GET /api/compliance/violations/{} [correlationId: {}]", rosterId, correlationId);

        ViolationDetailsResponse response = complianceService.getViolationsByRosterId(rosterId, correlationId);

        return ResponseEntity.ok(response);
    }
}