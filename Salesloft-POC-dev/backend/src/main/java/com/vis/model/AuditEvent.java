package com.vis.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "audit_events", indexes = {
        @Index(name = "idx_audit_entity", columnList = "entity_type, entity_id"),
        @Index(name = "idx_audit_timestamp", columnList = "timestamp")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Column(name = "action_type", nullable = false, length = 50)
    private String actionType;

    @Column(name = "actor", nullable = false, length = 255)
    private String actor;

    @Column(name = "actor_user_id")
    private Long actorUserId;

    @Column(name = "facility_context")
    private Long facilityContext;

    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "changes", columnDefinition = "jsonb")
    private String changes;

    @Column(name = "before_summary", columnDefinition = "TEXT")
    private String beforeSummary;

    @Column(name = "after_summary", columnDefinition = "TEXT")
    private String afterSummary;

    @Column(name = "context_facility_id")
    private Long contextFacilityId;

    @Column(name = "context_roster_week", length = 50)
    private String contextRosterWeek;

    @Column(name = "context_correlation_id", length = 100)
    private String contextCorrelationId;

    @Column(name = "result_status", length = 20, nullable = false)
    private String resultStatus;

    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = Instant.now();
        }
        if (resultStatus == null) {
            resultStatus = "SUCCESS";
        }
    }
}