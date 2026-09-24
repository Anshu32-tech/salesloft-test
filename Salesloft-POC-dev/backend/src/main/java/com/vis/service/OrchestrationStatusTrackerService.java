package com.vis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrchestrationStatusTrackerService {

    private final Map<String, OrchestrationStatus> statusMap = new ConcurrentHashMap<>();

    public void trackOrchestrationStart(String correlationId, Long managerId, Long facilityId) {
        log.debug("Tracking orchestration start [correlationId: {}]", correlationId);

        OrchestrationStatus status = new OrchestrationStatus();
        status.setCorrelationId(correlationId);
        status.setManagerId(managerId);
        status.setFacilityId(facilityId);
        status.setStatus("in_progress");
        status.setStartTime(Instant.now());

        statusMap.put(correlationId, status);
    }

    public void trackOrchestrationSuccess(String correlationId, Long rosterId) {
        log.debug("Tracking orchestration success [correlationId: {}]", correlationId);

        OrchestrationStatus status = statusMap.get(correlationId);
        if (status != null) {
            status.setStatus("completed");
            status.setEndTime(Instant.now());
            status.setRosterId(rosterId);
        }
    }

    public void trackOrchestrationFailure(String correlationId, String failureClassification) {
        log.debug("Tracking orchestration failure [correlationId: {}, classification: {}]",
                correlationId, failureClassification);

        OrchestrationStatus status = statusMap.get(correlationId);
        if (status != null) {
            status.setStatus("failed");
            status.setEndTime(Instant.now());
            status.setFailureClassification(failureClassification);
        }
    }

    public OrchestrationStatus getStatus(String correlationId) {
        return statusMap.get(correlationId);
    }

    public void clearStatus(String correlationId) {
        statusMap.remove(correlationId);
    }

    public static class OrchestrationStatus {
        private String correlationId;
        private Long managerId;
        private Long facilityId;
        private String status;
        private Instant startTime;
        private Instant endTime;
        private Long rosterId;
        private String failureClassification;

        public String getCorrelationId() {
            return correlationId;
        }

        public void setCorrelationId(String correlationId) {
            this.correlationId = correlationId;
        }

        public Long getManagerId() {
            return managerId;
        }

        public void setManagerId(Long managerId) {
            this.managerId = managerId;
        }

        public Long getFacilityId() {
            return facilityId;
        }

        public void setFacilityId(Long facilityId) {
            this.facilityId = facilityId;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public Instant getStartTime() {
            return startTime;
        }

        public void setStartTime(Instant startTime) {
            this.startTime = startTime;
        }

        public Instant getEndTime() {
            return endTime;
        }

        public void setEndTime(Instant endTime) {
            this.endTime = endTime;
        }

        public Long getRosterId() {
            return rosterId;
        }

        public void setRosterId(Long rosterId) {
            this.rosterId = rosterId;
        }

        public String getFailureClassification() {
            return failureClassification;
        }

        public void setFailureClassification(String failureClassification) {
            this.failureClassification = failureClassification;
        }
    }
}