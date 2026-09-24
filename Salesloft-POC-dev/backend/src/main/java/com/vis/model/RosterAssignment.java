package com.vis.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "roster_assignments")
public class RosterAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long assignmentId;

    @Column(name = "roster_id", nullable = false)
    private Long rosterId;

    @Column(name = "staff_id", nullable = false)
    private Long staffId;

    @Column(name = "shift_type")
    private String shiftType;

    @Column(name = "start_time")
    private java.time.LocalTime startTime;

    @Column(name = "end_time")
    private java.time.LocalTime endTime;

    @Column(name = "assignment_date")
    private LocalDate assignmentDate;

    @Column(name = "created_at")
    private Instant createdAt;

    @Transient
    private Long shiftTemplateId;

    @Transient
    private String dayOfWeek;

    @Transient
    private String status;

    @Transient
    private Instant updatedAt;
}
