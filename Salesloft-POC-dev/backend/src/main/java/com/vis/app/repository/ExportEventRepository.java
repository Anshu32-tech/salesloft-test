package com.vis.app.repository;

import com.vis.app.model.ExportEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExportEventRepository extends JpaRepository<ExportEvent, Long> {
    
    List<ExportEvent> findByRosterIdOrderByExportTimestampDesc(Long rosterId);
    
    List<ExportEvent> findByActorIdOrderByExportTimestampDesc(String actorId);
}