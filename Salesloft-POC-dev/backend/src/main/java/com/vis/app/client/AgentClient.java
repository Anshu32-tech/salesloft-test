package com.vis.app.client;

import com.vis.app.dto.*;
import com.vis.app.exception.GenerationFailureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class AgentClient {

    @Value("${agent.service.url:http://localhost:8000}")
    private String agentServiceBaseUrl;

    private final RestTemplate restTemplate;

    public AgentClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public RosterGenerationResponseDTO callRosterGenerationOrchestration(RosterGenerationRequestDTO request) {
        
        String endpoint = agentServiceBaseUrl + "/agents/roster_generation/execute";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<RosterGenerationRequestDTO> httpEntity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                endpoint,
                HttpMethod.POST,
                httpEntity,
                Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return mapOrchestrationResponse(response.getBody());
            } else {
                throw new GenerationFailureException(
                    "Orchestration returned non-success status: " + response.getStatusCode(),
                    GenerationFailureException.FailureType.ORCHESTRATION_UNAVAILABLE
                );
            }

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new GenerationFailureException(
                "Orchestration service error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString(),
                GenerationFailureException.FailureType.ORCHESTRATION_UNAVAILABLE,
                e
            );
        } catch (Exception e) {
            throw new GenerationFailureException(
                "Failed to connect to orchestration service: " + e.getMessage(),
                GenerationFailureException.FailureType.ORCHESTRATION_UNAVAILABLE,
                e
            );
        }
    }

    @SuppressWarnings("unchecked")
    private RosterGenerationResponseDTO mapOrchestrationResponse(Map<String, Object> responseBody) {
        
        RosterGenerationResponseDTO dto = new RosterGenerationResponseDTO();

        dto.setStatus((String) responseBody.getOrDefault("status", "failure"));

        List<Map<String, Object>> assignmentsData = (List<Map<String, Object>>) responseBody.get("draftAssignments");
        if (assignmentsData != null) {
            List<AssignmentDTO> assignments = new ArrayList<>();
            for (Map<String, Object> assignmentData : assignmentsData) {
                AssignmentDTO assignment = new AssignmentDTO(
                    (Integer) assignmentData.get("assignmentId"),
                    (Integer) assignmentData.get("staffId"),
                    (Integer) assignmentData.get("shiftId"),
                    (String) assignmentData.get("day"),
                    (String) assignmentData.get("startTime"),
                    (String) assignmentData.get("endTime"),
                    (String) assignmentData.get("role")
                );
                assignments.add(assignment);
            }
            dto.setDraftAssignments(assignments);
        }

        Map<String, Object> summaryData = (Map<String, Object>) responseBody.get("aiSuggestionSummary");
        if (summaryData != null) {
            AiSuggestionSummaryDTO summary = new AiSuggestionSummaryDTO(
                (Integer) summaryData.get("totalShiftsGenerated"),
                (String) summaryData.get("optimizationNotes"),
                (String) summaryData.get("rationaleSummary")
            );
            dto.setAiSuggestionSummary(summary);
        }

        List<Map<String, Object>> warningsData = (List<Map<String, Object>>) responseBody.get("warnings");
        if (warningsData != null) {
            List<WarningDTO> warnings = new ArrayList<>();
            for (Map<String, Object> warningData : warningsData) {
                WarningDTO warning = new WarningDTO(
                    (Integer) warningData.get("warningId"),
                    (String) warningData.get("severity"),
                    (String) warningData.get("message"),
                    (Integer) warningData.get("affectedShiftId"),
                    (Integer) warningData.get("affectedStaffId")
                );
                warnings.add(warning);
            }
            dto.setWarnings(warnings);
        }

        List<Map<String, Object>> unfilledData = (List<Map<String, Object>>) responseBody.get("unfilledShifts");
        if (unfilledData != null) {
            List<UnfilledShiftDTO> unfilledShifts = new ArrayList<>();
            for (Map<String, Object> shiftData : unfilledData) {
                UnfilledShiftDTO shift = new UnfilledShiftDTO(
                    (Integer) shiftData.get("shiftId"),
                    (String) shiftData.get("day"),
                    (String) shiftData.get("startTime"),
                    (String) shiftData.get("endTime"),
                    (String) shiftData.get("role"),
                    (String) shiftData.get("reason")
                );
                unfilledShifts.add(shift);
            }
            dto.setUnfilledShifts(unfilledShifts);
        }

        dto.setRefinedProposalNotes((String) responseBody.get("refinedProposalNotes"));

        return dto;
    }
}