package com.vis.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "roster_compliance_issues")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RosterComplianceIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "roster_id", nullable = false)
    private Long rosterId;

    @Column(name = "issue_type", nullable = false, length = 100)
    private String issueType;

    @Column(name = "severity", nullable = false, length = 50)
    private String severity;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "affected_staff_ids", columnDefinition = "bigint[]")
    private Long[] affectedStaffIds;
}