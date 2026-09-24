package com.vis.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "rosters")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Roster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    @Column(name = "facility_id", nullable = false)
    private Long facilityId;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    @Column(name = "generated_at")
    private Instant generatedAt;

    @Column(name = "generated_by")
    private Long generatedBy;

    @Column(name = "langgraph_request_payload", columnDefinition = "jsonb")
    private String langgraphRequestPayload;

    @Column(name = "langgraph_response_payload", columnDefinition = "jsonb")
    private String langgraphResponsePayload;

    @PrePersist
    protected void onCreate() {
        if (generatedAt == null) {
            generatedAt = Instant.now();
        }
        if (status == null) {
            status = "GENERATED";
        }
    }
}