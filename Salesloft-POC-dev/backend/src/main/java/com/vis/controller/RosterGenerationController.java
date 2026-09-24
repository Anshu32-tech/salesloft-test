package com.vis.controller;

import com.vis.dto.RosterComplianceResponse;
import com.vis.dto.RosterGenerationRequest;
import com.vis.dto.RosterGenerationResponse;
import com.vis.exception.AiOrchestrationException;
import com.vis.exception.AgentOutputValidationException;
import com.vis.service.AiOrchestrationService;
import com.vis.service.ComplianceService;
import com.vis.util.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/rosters")
@RequiredArgsConstructor
public class RosterGenerationController {

    private final AiOrchestrationService orchestrationService;
    private final SecurityContextHelper securityContextHelper;
    private final ComplianceService complianceService;

    @PostMapping("/generate")
    public ResponseEntity<RosterGenerationResponse> generateRoster(
            @Valid @RequestBody RosterGenerationRequest request,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {

        if (correlationId == null || correlationId.trim().isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }

        if (request.getTargetWeekStart() == null && request.getWeekStartDate() == null) {
            throw new com.vis.exception.RosterValidationException("Either weekStartDate or targetWeekStart must be provided");
        }
        if (request.getTargetWeekStart() == null) {
            request.setTargetWeekStart(request.getWeekStartDate());
        }
        if (request.getTargetWeekEnd() == null) {
            request.setTargetWeekEnd(request.getTargetWeekStart().plusDays(6));
        }

        log.info("Received roster generation request for facility {} week {}-{} [correlationId: {}]",
                request.getFacilityId(), request.getTargetWeekStart(), request.getTargetWeekEnd(), correlationId);

        Long managerId = securityContextHelper.getCurrentUserId();
        securityContextHelper.validateManagerRole();
        securityContextHelper.validateFacilityAccess(request.getFacilityId());

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> constraintsMap = request.getManagerConstraints() instanceof Map
                    ? (Map<String, Object>) request.getManagerConstraints()
                    : java.util.Collections.emptyMap();

            RosterGenerationResponse response = orchestrationService.generateRoster(
                    request.getFacilityId(),
                    request.getTargetWeekStart(),
                    request.getTargetWeekEnd(),
                    constraintsMap,
                    managerId,
                    correlationId);

            log.info("Roster generation completed successfully [rosterId: {}, correlationId: {}]",
                    response.getRosterId(), correlationId);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (AgentOutputValidationException e) {
            log.error("Agent output validation failed [correlationId: {}]: {}", correlationId, e.getMessage());
            throw e;

        } catch (AiOrchestrationException e) {
            log.error("AI orchestration failed [correlationId: {}]: {}", correlationId, e.getMessage());
            throw e;
        }
    }

    @GetMapping("/{rosterId}/compliance")
    public ResponseEntity<RosterComplianceResponse> getRosterCompliance(
            @PathVariable Long rosterId,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {

        if (correlationId == null || correlationId.trim().isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }

        RosterComplianceResponse response = complianceService.getRosterComplianceView(rosterId, correlationId);
        return ResponseEntity.ok(response);
    }
}