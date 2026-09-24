package com.vis.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "shift_assignments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "staff_id", nullable = false)
    private Long staffId;

    @Column(name = "facility_id", nullable = false)
    private Long facilityId;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "shift_type", nullable = false, length = 50)
    private String shiftType;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "weekly_roster_id")
    private Long weeklyRosterId;

    @Column(name = "updated_by")
    private Long updatedBy;

    public void setId(Object id) {
        if (id instanceof Long) {
            this.id = (Long) id;
        } else if (id != null) {
            try {
                this.id = Long.parseLong(id.toString());
            } catch (Exception e) {
                this.id = Math.abs((long) id.hashCode());
            }
        }
    }

    public Long getWeeklyRosterId() {
        return weeklyRosterId != null ? weeklyRosterId : id;
    }

    public void setWeeklyRosterId(Object weeklyRosterId) {
        if (weeklyRosterId instanceof Long) {
            this.weeklyRosterId = (Long) weeklyRosterId;
        } else if (weeklyRosterId != null) {
            try {
                this.weeklyRosterId = Long.parseLong(weeklyRosterId.toString());
            } catch (Exception e) {
                this.weeklyRosterId = Math.abs((long) weeklyRosterId.hashCode());
            }
        }
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}