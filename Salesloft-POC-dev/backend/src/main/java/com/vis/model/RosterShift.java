package com.vis.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "roster_shifts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RosterShift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "roster_id", nullable = false)
    private Long rosterId;

    @Column(name = "staff_id", nullable = false)
    private Long staffId;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "shift_type", nullable = false, length = 50)
    private String shiftType;

    @Column(name = "is_holiday")
    private Boolean isHoliday;

    @Column(name = "is_manual_override")
    private Boolean isManualOverride;

    @PrePersist
    protected void onCreate() {
        if (isHoliday == null) {
            isHoliday = false;
        }
        if (isManualOverride == null) {
            isManualOverride = false;
        }
    }
}