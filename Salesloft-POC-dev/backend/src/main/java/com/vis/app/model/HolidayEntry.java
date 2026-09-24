package com.vis.app.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity(name = "AppHolidayEntry")
@Table(name = "holiday_entries",
       uniqueConstraints = @UniqueConstraint(
               columnNames = {"facility_id", "region", "date", "effective_from"}),
       indexes = {
           @Index(name = "idx_holiday_region_facility_date", 
                  columnList = "region, facility_id, date"),
           @Index(name = "idx_holiday_effective_dates", 
                  columnList = "effective_from, effective_to")
       })
@Data
public class HolidayEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(nullable = false, length = 100)
    private String region;

    @Column(name = "facility_id", nullable = false)
    private Long facilityId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false, updatable = false, length = 255)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 255)
    private String updatedBy;
}