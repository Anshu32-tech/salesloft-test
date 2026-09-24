package com.vis.model;

import jakarta.persistence.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "weekly_rosters")
public class WeeklyRoster {

    private static final Logger logger = LoggerFactory.getLogger(WeeklyRoster.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "facility_id", nullable = false)
    private Long facilityId;

    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    @Column(name = "week_end_date", nullable = false)
    private LocalDate weekEndDate;

    @Column(name = "status", length = 50)
    private String status = "DRAFT";

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @Column(name = "generated_by")
    private Long generatedBy;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "published_by")
    private Long publishedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version
    private Long version = 1L;

    public Long getRosterId() {
        return id;
    }

    public String getWeekIdentifier() {
        return weekStartDate != null ? weekStartDate.toString() : null;
    }

    /**
     * Accepts either a plain ISO date ({@code 2026-07-27}) or an ISO week identifier
     * ({@code 2026-W31}), which is what {@code <input type="week">} submits from the UI.
     * An unparseable value is rejected outright rather than logged and swallowed, since
     * leaving week_start_date/week_end_date null only defers the failure to a NOT NULL
     * violation at insert time with no useful message for the manager.
     */
    public void setWeekIdentifier(String weekIdentifier) {
        if (weekIdentifier == null) {
            return;
        }
        this.weekStartDate = parseWeekStartDate(weekIdentifier);
        this.weekEndDate = this.weekStartDate.plusDays(6);
    }

    private static LocalDate parseWeekStartDate(String weekIdentifier) {
        try {
            if (weekIdentifier.contains("-W")) {
                int year = Integer.parseInt(weekIdentifier.substring(0, weekIdentifier.indexOf("-W")));
                int week = Integer.parseInt(weekIdentifier.substring(weekIdentifier.indexOf("-W") + 2));
                return LocalDate.ofYearDay(year, 1)
                        .with(java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR, week)
                        .with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
            }
            return LocalDate.parse(weekIdentifier);
        } catch (Exception e) {
            logger.warn("Failed to parse weekIdentifier '{}': {}", weekIdentifier, e.getMessage());
            throw new IllegalArgumentException(
                    "Invalid week identifier format: " + weekIdentifier + " (expected YYYY-MM-DD or YYYY-Www)", e);
        }
    }

    public Long getVersion() {
        return version != null ? version : 1L;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public Long getLastModifiedBy() {
        return publishedBy != null ? publishedBy : generatedBy;
    }

    public void setLastModifiedBy(Long lastModifiedBy) {
        this.publishedBy = lastModifiedBy;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (generatedAt == null) {
            generatedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public WeeklyRoster() {
    }

    public WeeklyRoster(Long facilityId, LocalDate weekStartDate, LocalDate weekEndDate) {
        this.facilityId = facilityId;
        this.weekStartDate = weekStartDate;
        this.weekEndDate = weekEndDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFacilityId() {
        return facilityId;
    }

    public void setFacilityId(Long facilityId) {
        this.facilityId = facilityId;
    }

    public LocalDate getWeekStartDate() {
        return weekStartDate;
    }

    public void setWeekStartDate(LocalDate weekStartDate) {
        this.weekStartDate = weekStartDate;
    }

    public LocalDate getWeekEndDate() {
        return weekEndDate;
    }

    public void setWeekEndDate(LocalDate weekEndDate) {
        this.weekEndDate = weekEndDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public Long getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(Long generatedBy) {
        this.generatedBy = generatedBy;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public Long getPublishedBy() {
        return publishedBy;
    }

    public void setPublishedBy(Long publishedBy) {
        this.publishedBy = publishedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}