package com.vis.repository;

import com.vis.model.RosterHolidayWarning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RosterHolidayWarningRepository extends JpaRepository<RosterHolidayWarning, Long> {

    List<RosterHolidayWarning> findByRosterId(Long rosterId);
}