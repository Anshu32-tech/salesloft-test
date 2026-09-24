package com.vis.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "roster_holiday_warnings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RosterHolidayWarning {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "roster_id", nullable = false)
    private Long rosterId;

    @Column(name = "holiday_date", nullable = false)
    private LocalDate holidayDate;

    @Column(name = "holiday_name", nullable = false, length = 200)
    private String holidayName;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "insufficient_coverage")
    private Boolean insufficientCoverage;

    @PrePersist
    protected void onCreate() {
        if (insufficientCoverage == null) {
            insufficientCoverage = false;
        }
    }
}