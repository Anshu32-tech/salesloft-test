package com.vis.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "facility_user_scopes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacilityUserScope {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "facility_id", nullable = false)
    private Long facilityId;

    @Column(name = "facility_name", nullable = false, length = 200)
    private String facilityName;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}