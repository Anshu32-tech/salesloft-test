package com.vis.app.repository;

import com.vis.app.model.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("appAuditEventRepository")
public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {
}