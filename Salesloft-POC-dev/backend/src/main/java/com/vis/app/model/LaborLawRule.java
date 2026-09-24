package com.vis.app.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity(name = "AppLaborLawRule")
@Table(name = "labor_law_rules", indexes = {
    @Index(name = "idx_labor_law_lookup", columnList = "facility_id, region, effective_date")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LaborLawRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Facility ID is required")
    @Column(name = "facility_id", nullable = false)
    private Long facilityId;

    @NotBlank(message = "Region is required")
    @Column(name = "region", nullable = false, length = 100)
    private String region;

    @NotNull(message = "Effective date is required")
    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @NotBlank(message = "Rule type is required")
    @Column(name = "rule_type", nullable = false, length = 100)
    private String ruleType;

    @NotBlank(message = "Rule value is required")
    @Column(name = "rule_value", nullable = false, columnDefinition = "TEXT")
    private String ruleValue;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @NotBlank(message = "Created by is required")
    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}