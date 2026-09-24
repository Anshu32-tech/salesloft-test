package com.vis.app.service;

import com.vis.app.client.AgentClient;
import com.vis.app.dto.*;
import com.vis.app.exception.GenerationFailureException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RosterGenerationService {

    private final AgentClient agentClient;

    @Autowired
    public RosterGenerationService(AgentClient agentClient) {
        this.agentClient = agentClient;
    }

    @Transactional
    public RosterGenerationResponseDTO generateRoster(RosterGenerationRequestDTO request) {
        
        if (request.getWeekStartDate() == null || request.getWeekStartDate().trim().isEmpty()) {
            throw new IllegalArgumentException("weekStartDate is required");
        }

        RosterGenerationResponseDTO orchestrationResult;
        try {
            orchestrationResult = agentClient.callRosterGenerationOrchestration(request);
        } catch (Exception e) {
            throw new GenerationFailureException(
                "Roster generation orchestration failed: " + e.getMessage(),
                GenerationFailureException.FailureType.ORCHESTRATION_UNAVAILABLE,
                e
            );
        }

        if (orchestrationResult == null) {
            throw new GenerationFailureException(
                "Orchestration returned null result",
                GenerationFailureException.FailureType.ORCHESTRATION_UNAVAILABLE
            );
        }

        if ("failure".equals(orchestrationResult.getStatus()) && 
            (orchestrationResult.getDraftAssignments() == null || orchestrationResult.getDraftAssignments().isEmpty())) {
            
            if (orchestrationResult.getUnfilledShifts() != null && !orchestrationResult.getUnfilledShifts().isEmpty()) {
                throw new GenerationFailureException(
                    "Prerequisite data inadequate: no available staff or insufficient qualifications",
                    GenerationFailureException.FailureType.PREREQUISITE_DATA_INADEQUATE
                );
            }
        }

        return orchestrationResult;
    }
}