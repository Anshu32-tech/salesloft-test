package com.vis.service;

import com.vis.client.LangGraphClient;
import com.vis.dto.*;
import com.vis.exception.AiOrchestrationException;
import com.vis.exception.AgentOutputValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiOrchestrationService {

    private final AiInputAssemblerService inputAssemblerService;
    private final AiOutputTranslatorService outputTranslatorService;
    private final LangGraphClient langGraphClient;
    private final ValidationService validationService;
    private final ComplianceService complianceService;
    private final RosterService rosterService;
    private final AuditService auditService;
    private final OrchestrationStatusTrackerService statusTrackerService;

    @Transactional
    public RosterGenerationResponse generateRoster(
            Long facilityId,
            LocalDate targetWeekStart,
            LocalDate targetWeekEnd,
            Map<String, Object> managerConstraints,
            Long managerId,
            String correlationId) {

        log.info("Starting AI roster generation for facility {} week {}-{} [correlationId: {}]",
                facilityId, targetWeekStart, targetWeekEnd, correlationId);

        Instant startTime = Instant.now();
        statusTrackerService.trackOrchestrationStart(correlationId, managerId, facilityId);

        try {
            auditService.logAiOrchestrationStart(correlationId, managerId, facilityId,
                    targetWeekStart.toString(), targetWeekEnd.toString());

            LangGraphAgentRequest agentRequest = inputAssemblerService.assembleInput(
                    facilityId, targetWeekStart, targetWeekEnd, managerConstraints, correlationId);

            LangGraphAgentResponse agentResponse = langGraphClient.invokeRosterGenerationWorkflow(
                    agentRequest, correlationId);

            if ("error".equals(agentResponse.getStatus())) {
                throw new AiOrchestrationException(
                        "LangGraph workflow returned error status",
                        correlationId,
                        "agent_error");
            }

            RosterGenerationResponse translatedResponse = outputTranslatorService.translateOutput(
                    agentResponse, correlationId);

            validationService.validateAiGeneratedRoster(
                    translatedResponse.getGeneratedAssignments(),
                    facilityId,
                    targetWeekStart,
                    targetWeekEnd,
                    correlationId);

            complianceService.validateAiGeneratedRosterCompliance(
                    translatedResponse.getGeneratedAssignments(),
                    facilityId,
                    targetWeekStart,
                    targetWeekEnd,
                    correlationId);

            Long rosterId = rosterService.persistAiGeneratedDraftRoster(
                    facilityId,
                    targetWeekStart,
                    targetWeekEnd,
                    translatedResponse.getGeneratedAssignments(),
                    translatedResponse.getComplianceIssues(),
                    translatedResponse.getRationaleAgent1(),
                    translatedResponse.getRationaleAgent2(),
                    translatedResponse.getOptimizationNotes(),
                    translatedResponse.getUnresolvedWarnings(),
                    managerId,
                    correlationId);

            translatedResponse.setRosterId(rosterId);
            translatedResponse.setStatus("draft_generated");
            translatedResponse.setCorrelationId(UUID.fromString(correlationId));
            translatedResponse.setGeneratedAt(Instant.now());

            Instant endTime = Instant.now();
            statusTrackerService.trackOrchestrationSuccess(correlationId, rosterId);
            auditService.logAiOrchestrationSuccess(correlationId, managerId, facilityId,
                    rosterId, startTime, endTime);

            log.info("AI roster generation completed successfully for facility {} [rosterId: {}, correlationId: {}]",
                    facilityId, rosterId, correlationId);

            return translatedResponse;

        } catch (AgentOutputValidationException e) {
            log.error("Agent output validation failed [correlationId: {}]: {}", correlationId, e.getMessage());
            statusTrackerService.trackOrchestrationFailure(correlationId, "schema_validation_failed");
            auditService.logAiOrchestrationFailure(correlationId, managerId, facilityId,
                    "schema_validation_failed", e.getMessage(), startTime, Instant.now());
            throw e;

        } catch (AiOrchestrationException e) {
            log.error("AI orchestration failed [correlationId: {}]: {}", correlationId, e.getMessage());
            statusTrackerService.trackOrchestrationFailure(correlationId, e.getFailureClassification());
            auditService.logAiOrchestrationFailure(correlationId, managerId, facilityId,
                    e.getFailureClassification(), e.getMessage(), startTime, Instant.now());
            throw e;

        } catch (Exception e) {
            log.error("Unexpected error during AI orchestration [correlationId: {}]: {}", correlationId, e.getMessage(), e);
            statusTrackerService.trackOrchestrationFailure(correlationId, "transient_failure");
            auditService.logAiOrchestrationFailure(correlationId, managerId, facilityId,
                    "transient_failure", e.getMessage(), startTime, Instant.now());
            throw new AiOrchestrationException(
                    "Unexpected error during roster generation: " + e.getMessage(),
                    correlationId,
                    "transient_failure",
                    e);
        }
    }
}