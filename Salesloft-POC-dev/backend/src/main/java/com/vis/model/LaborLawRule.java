package com.vis.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Slf4j
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "labor_law_rule")
public class LaborLawRule {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "facility_id")
    private Long facilityId;

    @Column(name = "region", length = 100)
    private String region;

    @Column(name = "rule_code", nullable = false, length = 100)
    private String ruleCode;

    @Column(name = "rule_description", nullable = false, columnDefinition = "TEXT")
    private String ruleDescription;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "rule_parameters", columnDefinition = "TEXT")
    private String ruleParameters;

    @Column(name = "created_at")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public String getRuleType() {
        return this.ruleCode;
    }

    public String getDescription() {
        return this.ruleDescription;
    }

    public Double getMaxHoursPerDay() {
        Double value = parseNumericParameter("max_hours_per_day", "maxHoursPerDay");
        return value != null ? value : 9.0;
    }

    public Double getMaxHoursPerWeek() {
        Double value = parseNumericParameter("max_hours", "max_hours_per_week", "maxHoursPerWeek");
        return value != null ? value : 48.0;
    }

    public Double getMinRestHours() {
        Double value = parseNumericParameter("min_rest", "min_rest_hours", "minRestHours");
        return value != null ? value : 11.0;
    }

    public Integer getMaxConsecutiveDays() {
        Double value = parseNumericParameter("max_consecutive_days", "maxConsecutiveDays");
        return value != null ? value.intValue() : 6;
    }

    public Double getWeeklyOffHours() {
        Double value = parseNumericParameter("weekly_off_hours", "weeklyOffHours");
        return value != null ? value : 24.0;
    }

    public Double getBreakAfterHours() {
        Double value = parseNumericParameter("break_after_hours", "breakAfterHours");
        return value != null ? value : 5.0;
    }

    public Double getBreakDurationMins() {
        Double value = parseNumericParameter("break_duration_mins", "breakDurationMins");
        return value != null ? value : 30.0;
    }

    public Double getMaxSpreadOver() {
        Double value = parseNumericParameter("max_spread_over", "maxSpreadOver");
        return value != null ? value : 10.5;
    }

    public Double getUrgentSpreadOver() {
        Double value = parseNumericParameter("urgent_spread_over", "urgentSpreadOver");
        return value != null ? value : 12.0;
    }

    /**
     * Parse ruleParameters as JSON and extract a specific named numeric field,
     * trying each candidate key in order. Returns null (triggering the caller's
     * default) if the field is absent or ruleParameters isn't valid JSON.
     */
    private Double parseNumericParameter(String... candidateKeys) {
        if (ruleParameters == null || ruleParameters.isBlank()) {
            return null;
        }
        try {
            JsonNode node = OBJECT_MAPPER.readTree(ruleParameters);
            for (String key : candidateKeys) {
                if (node.has(key) && node.get(key).isNumber()) {
                    return node.get(key).asDouble();
                }
            }
            return null;
        } catch (Exception e) {
            log.warn("Failed to parse ruleParameters JSON for rule {} (ruleCode: {}); falling back to default. Error: {}",
                    id, ruleCode, e.getMessage());
            return null;
        }
    }
}