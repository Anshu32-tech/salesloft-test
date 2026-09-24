package com.vis.service;

import com.vis.dto.AuditEntryDTO;
import com.vis.exception.InvalidFilterException;
import com.vis.model.AuditEvent;
import com.vis.repository.AuditEventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Business logic for audit retrieval.
 * Applies facility scoping and server-driven filtering.
 * Maps AuditEvent entities to display-safe AuditEntryDTO.
 */
@Service
@Transactional(readOnly = true)
public class AuditService {

    private final AuditEventRepository auditEventRepository;
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_INSTANT;

    public AuditService(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    /**
     * Retrieve audit entries with filtering and facility scoping.
     * Facility scoping is mandatory - WHERE facilityId = :facilityId.
     * Applies server-driven filtering by entityType, entityId, date range, actorId, action.
     * Maps AuditEvent entities to AuditEntryDTO with human-readable contextualSummary.
     *
     * @param entityType optional filter by entity type
     * @param entityId optional filter by entity ID
     * @param startDate optional filter by start date
     * @param endDate optional filter by end date
     * @param actorId optional filter by actor ID
     * @param action optional filter by action type
     * @param facilityId mandatory facility ID for scoping
     * @param pageable pagination parameters
     * @return paginated audit entries
     */
    public Page<AuditEntryDTO> retrieveAuditEntries(
            String entityType,
            Long entityId,
            Instant startDate,
            Instant endDate,
            String actorId,
            String action,
            Long facilityId,
            Pageable pageable) {

        // Query repository with facility scoping and filters
        Page<AuditEvent> auditEvents = auditEventRepository.findByFacilityIdAndFilters(
                facilityId, entityType, entityId, startDate, endDate, actorId, action, pageable);

        // Map to DTO with human-readable contextualSummary
        return auditEvents.map(this::mapToDTO);
    }

    /**
     * Map AuditEvent entity to AuditEntryDTO.
     * Condenses beforeSnapshot/afterSnapshot to human-readable contextualSummary.
     * Does not expose sensitive internal payloads.
     */
    private AuditEntryDTO mapToDTO(AuditEvent event) {
        AuditEntryDTO dto = new AuditEntryDTO();
        dto.setId(event.getId());
        dto.setTimestamp(formatTimestamp(event.getTimestamp()));
        dto.setActor(formatActor(event.getActor()));
        dto.setActionType(event.getActionType());
        dto.setEntityType(event.getEntityType());
        dto.setEntityIdentifier(event.getEntityId() != null ? String.valueOf(event.getEntityId()) : null);
        dto.setResultStatus(event.getResultStatus());
        dto.setContextualSummary(buildContextualSummary(event));
        return dto;
    }

    /**
     * Format timestamp to ISO 8601 string.
     */
    private String formatTimestamp(Instant timestamp) {
        return timestamp != null ? ISO_FORMATTER.format(timestamp) : null;
    }

    /**
     * Format actor to human-readable string.
     * In a real implementation, this might look up user name from actor ID.
     */
    private String formatActor(String actor) {
        // TODO: Optionally look up human-readable actor name from actor ID
        return actor != null ? actor : "Unknown";
    }

    /**
     * Build human-readable contextual summary from beforeSnapshot/afterSnapshot.
     * Display-safe form - does not expose sensitive internal payloads.
     */
    private String buildContextualSummary(AuditEvent event) {
        StringBuilder summary = new StringBuilder();
        
        summary.append(event.getActionType()).append(" on ")
               .append(event.getEntityType()).append(" ")
               .append(event.getEntityId());

        // Add result status context
        if (event.getResultStatus() != null) {
            summary.append(" - ").append(event.getResultStatus());
        }

        // Optionally add high-level change summary without exposing raw payloads
        // For now, keep it simple - do not expose beforeSnapshot/afterSnapshot directly
        // In a real implementation, this could parse snapshots and show field-level changes
        // e.g., "Updated field X from A to B"

        return summary.toString();
    }

    @Transactional
    public void logRosterDraftSaved(Long rosterId, Long managerId, String weekIdentifier, String facilityId, boolean isNewRoster) {
        AuditEvent event = AuditEvent.builder()
                .entityType("ROSTER")
                .entityId(rosterId)
                .actionType(isNewRoster ? "CREATE" : "UPDATE")
                .actor(managerId != null ? "manager" + managerId : "System")
                .actorUserId(managerId)
                .contextFacilityId(facilityId != null ? Long.valueOf(facilityId) : null)
                .contextRosterWeek(weekIdentifier)
                .resultStatus("SUCCESS")
                .build();
        auditEventRepository.save(event);
    }

    public void logRosterDraftSaved(Long rosterId, Long managerId, String weekIdentifier, String facilityId) {
        logRosterDraftSaved(rosterId, managerId, weekIdentifier, facilityId, false);
    }

    @Transactional
    public void logRosterPublished(Long rosterId, Long managerId, String weekIdentifier, String facilityId) {
        AuditEvent event = AuditEvent.builder()
                .entityType("ROSTER")
                .entityId(rosterId)
                .actionType("PUBLISH")
                .actor(managerId != null ? "manager" + managerId : "System")
                .actorUserId(managerId)
                .contextFacilityId(facilityId != null ? Long.valueOf(facilityId) : null)
                .contextRosterWeek(weekIdentifier)
                .resultStatus("SUCCESS")
                .build();
        auditEventRepository.save(event);
    }

    @Transactional
    public void logAiOrchestrationSuccess(String requestId, Long facilityId, Long userId, Long rosterId, Instant start, Instant end) {
        AuditEvent event = AuditEvent.builder()
                .entityType("ROSTER")
                .entityId(rosterId)
                .actionType("GENERATE")
                .actor(userId != null ? "manager" + userId : "System")
                .actorUserId(userId)
                .contextFacilityId(facilityId)
                .contextCorrelationId(requestId)
                .resultStatus("SUCCESS")
                .build();
        auditEventRepository.save(event);
    }

    @Transactional
    public void logAiOrchestrationFailure(String requestId, Long facilityId, Long userId, String errorCode, String errorMessage, Instant start, Instant end) {
        AuditEvent event = AuditEvent.builder()
                .entityType("ROSTER")
                .entityId(0L)
                .actionType("GENERATE")
                .actor(userId != null ? "manager" + userId : "System")
                .actorUserId(userId)
                .contextFacilityId(facilityId)
                .contextCorrelationId(requestId)
                .resultStatus("FAILURE")
                .afterSummary("Error: " + errorCode + " - " + errorMessage)
                .build();
        auditEventRepository.save(event);
    }

    @Transactional
    public void logAiOrchestrationStart(String requestId, Long facilityId, Long userId, String weekStartDate, String weekEndDate) {
        AuditEvent event = AuditEvent.builder()
                .entityType("ROSTER")
                .entityId(0L)
                .actionType("GENERATE")
                .actor(userId != null ? "manager" + userId : "System")
                .actorUserId(userId)
                .contextFacilityId(facilityId)
                .contextRosterWeek(weekStartDate)
                .contextCorrelationId(requestId)
                .resultStatus("SUCCESS")
                .beforeSummary("Started generation for week " + weekStartDate)
                .build();
        auditEventRepository.save(event);
    }

    @Transactional
    public void logShiftDeleted(com.vis.model.ShiftAssignment shift, Long managerId) {
        if (shift == null) return;
        AuditEvent event = AuditEvent.builder()
                .entityType("SHIFT")
                .entityId(shift.getId())
                .actionType("DELETE")
                .actor(managerId != null ? "manager" + managerId : "System")
                .actorUserId(managerId)
                .contextFacilityId(shift.getFacilityId())
                .resultStatus("SUCCESS")
                .build();
        auditEventRepository.save(event);
    }

    @Transactional
    public void logShiftCreated(com.vis.model.ShiftAssignment shift, Long managerId) {
        if (shift == null) return;
        AuditEvent event = AuditEvent.builder()
                .entityType("SHIFT")
                .entityId(shift.getId())
                .actionType("CREATE")
                .actor(managerId != null ? "manager" + managerId : "System")
                .actorUserId(managerId)
                .contextFacilityId(shift.getFacilityId())
                .resultStatus("SUCCESS")
                .build();
        auditEventRepository.save(event);
    }

    @Transactional
    public void logShiftUpdated(com.vis.model.ShiftAssignment shift, Long managerId) {
        if (shift == null) return;
        AuditEvent event = AuditEvent.builder()
                .entityType("SHIFT")
                .entityId(shift.getId())
                .actionType("UPDATE")
                .actor(managerId != null ? "manager" + managerId : "System")
                .actorUserId(managerId)
                .contextFacilityId(shift.getFacilityId())
                .resultStatus("SUCCESS")
                .build();
        auditEventRepository.save(event);
    }

    @Transactional
    public void recordRequestDecision(Long requestId, String decision, Long managerId, String reason, Instant timestamp) {
        AuditEvent event = AuditEvent.builder()
                .entityType("SHIFT_REQUEST")
                .entityId(requestId)
                .actionType("UPDATE")
                .actor(managerId != null ? "manager" + managerId : "System")
                .actorUserId(managerId)
                .resultStatus("SUCCESS")
                .afterSummary("Decision: " + decision + ", Reason: " + reason)
                .build();
        auditEventRepository.save(event);
    }
}
