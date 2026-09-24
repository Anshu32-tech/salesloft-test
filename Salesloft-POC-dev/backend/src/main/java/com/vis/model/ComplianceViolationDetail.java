package com.vis.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "compliance_violation_detail")
public class ComplianceViolationDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "check_result_id", nullable = false)
    private ComplianceCheckResult checkResult;

    @Column(name = "severity", nullable = false, length = 20)
    private String severity;

    @Column(name = "rule_reference", length = 255)
    private String ruleReference;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "affected_assignment_ids", columnDefinition = "TEXT")
    private String affectedAssignmentIds;

    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;

    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = Instant.now();
        }
    }
}