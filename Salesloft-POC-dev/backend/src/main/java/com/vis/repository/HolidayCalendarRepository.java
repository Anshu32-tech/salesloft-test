package com.vis.repository;

import com.vis.model.HolidayCalendar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HolidayCalendarRepository extends JpaRepository<HolidayCalendar, Long> {
    
    List<HolidayCalendar> findByFacilityIdAndDateBetween(Long facilityId, LocalDate startDate, LocalDate endDate);

    List<HolidayCalendar> findByFacilityIdAndDate(Long facilityId, LocalDate date);
}