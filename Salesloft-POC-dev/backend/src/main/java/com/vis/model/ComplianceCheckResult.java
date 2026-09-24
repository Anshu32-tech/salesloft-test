package com.vis.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "compliance_check_result")
public class ComplianceCheckResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "roster_id", nullable = false)
    private Long rosterId;

    @Column(name = "facility_id", nullable = false)
    private Long facilityId;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;

    @Column(name = "created_at")
    private Instant createdAt;

    @OneToMany(mappedBy = "checkResult", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ComplianceViolationDetail> violations = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (timestamp == null) {
            timestamp = Instant.now();
        }
    }
}