package com.vis.repository;

import com.vis.model.RosterStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RosterStatusHistoryRepository extends JpaRepository<RosterStatusHistory, Long> {

    List<RosterStatusHistory> findByRosterIdOrderByChangedAtDesc(Long rosterId);
}
