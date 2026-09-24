package com.vis.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "request_decision_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestDecisionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shift_change_request_id", nullable = false)
    private Long shiftChangeRequestId;

    @Column(name = "decision", nullable = false, length = 50)
    private String decision;

    @Column(name = "decided_by")
    private Long decidedBy;

    @Column(name = "decided_at", nullable = false)
    private Instant decidedAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // Note: In production, add relationships:
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "shift_change_request_id", insertable = false, updatable = false)
    // private ShiftChangeRequest shiftChangeRequest;
    //
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "decided_by", insertable = false, updatable = false)
    // private Staff decider;
}