package com.vis.dto;

/**
 * Read DTO for audit entry response.
 * Mirrors api_contracts response_body structure exactly.
 * Does not expose sensitive internal payloads (beforeSnapshot/afterSnapshot).
 */
public class AuditEntryDTO {

    private Long id;
    private String timestamp;
    private String actor;
    private String actionType;
    private String entityType;
    private String entityIdentifier;
    private String resultStatus;
    private String contextualSummary;

    public AuditEntryDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getActor() {
        return actor;
    }

    public void setActor(String actor) {
        this.actor = actor;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityIdentifier() {
        return entityIdentifier;
    }

    public void setEntityIdentifier(String entityIdentifier) {
        this.entityIdentifier = entityIdentifier;
    }

    public String getResultStatus() {
        return resultStatus;
    }

    public void setResultStatus(String resultStatus) {
        this.resultStatus = resultStatus;
    }

    public String getContextualSummary() {
        return contextualSummary;
    }

    public void setContextualSummary(String contextualSummary) {
        this.contextualSummary = contextualSummary;
    }
}