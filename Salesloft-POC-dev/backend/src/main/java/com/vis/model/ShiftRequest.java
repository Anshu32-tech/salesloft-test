package com.vis.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "shift_request")
public class ShiftRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Long requestId;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "request_type", nullable = false)
    private String requestType;
    
    @Column(name = "requested_date", nullable = false)
    private LocalDate requestedDate;
    
    @Column(name = "status", nullable = false)
    private String status;
    
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    
    @Column(name = "facility_id")
    private Long facilityId;
    
    @Column(name = "reason")
    private String reason;
}