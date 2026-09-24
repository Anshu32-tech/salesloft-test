package com.vis.repository;

import com.vis.model.Roster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RosterRepository extends JpaRepository<Roster, Long> {

    List<Roster> findByFacilityId(Long facilityId);

    List<Roster> findByWeekStartDate(LocalDate weekStartDate);

    List<Roster> findByStatus(String status);

    List<Roster> findByFacilityIdAndWeekStartDate(Long facilityId, LocalDate weekStartDate);

    List<Roster> findByFacilityIdAndWeekStartDateAndStatus(Long facilityId, LocalDate weekStartDate, String status);
}