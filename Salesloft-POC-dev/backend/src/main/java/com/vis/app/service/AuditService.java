package com.vis.app.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vis.app.model.AuditEvent;
import com.vis.app.repository.AuditEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service("appAuditService")
@RequiredArgsConstructor
public class AuditService {

    private final AuditEventRepository auditEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void logCreate(String entityType, Long entityId, String actorId, Map<String, Object> metadata) {
        AuditEvent event = new AuditEvent();
        event.setEntityType(entityType);
        event.setEntityId(entityId);
        event.setAction("CREATE");
        event.setActorId(actorId);
        event.setTimestamp(LocalDateTime.now());
        event.setMetadata(metadata);
        auditEventRepository.save(event);
    }

    @Transactional
    public void logUpdate(String entityType, Long entityId, String actorId, Map<String, Object> changes) {
        AuditEvent event = new AuditEvent();
        event.setEntityType(entityType);
        event.setEntityId(entityId);
        event.setAction("UPDATE");
        event.setActorId(actorId);
        event.setTimestamp(LocalDateTime.now());
        event.setChanges(changes);
        auditEventRepository.save(event);
    }

    @Transactional
    public void logDelete(String entityType, Long entityId, String actorId, Map<String, Object> metadata) {
        AuditEvent event = new AuditEvent();
        event.setEntityType(entityType);
        event.setEntityId(entityId);
        event.setAction("DELETE");
        event.setActorId(actorId);
        event.setTimestamp(LocalDateTime.now());
        event.setMetadata(metadata);
        auditEventRepository.save(event);
    }

    @Transactional
    public void logUpload(String entityType, Long entityId, String actorId, Map<String, Object> metadata) {
        AuditEvent event = new AuditEvent();
        event.setEntityType(entityType);
        event.setEntityId(entityId);
        event.setAction("UPLOAD");
        event.setActorId(actorId);
        event.setTimestamp(LocalDateTime.now());
        event.setMetadata(metadata);
        auditEventRepository.save(event);
    }

    @Transactional
    public void recordExportEvent(Long rosterId, String format, LocalDateTime timestamp, long byteCount, int recordCount, String actorId, String errorMessage) {
        AuditEvent event = new AuditEvent();
        event.setEntityType("ROSTER");
        event.setEntityId(rosterId);
        event.setAction("EXPORT");
        event.setActorId(actorId);
        event.setTimestamp(timestamp);

        // The export audit record is required to capture file size and row count, so keep
        // these alongside the event rather than discarding the arguments.
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("format", format);
        metadata.put("byteCount", byteCount);
        metadata.put("recordCount", recordCount);
        metadata.put("outcome", errorMessage == null ? "SUCCESS" : "FAILURE");
        if (errorMessage != null) {
            metadata.put("errorMessage", errorMessage);
        }
        event.setMetadata(metadata);

        auditEventRepository.save(event);
    }
}