package com.vis.repository;

import com.vis.model.HolidayEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HolidayEntryRepository extends JpaRepository<HolidayEntry, Long> {

    @Query("SELECT h FROM HolidayEntry h WHERE " +
           "(h.facilityId = :facilityId OR h.facilityId IS NULL) AND " +
           "(h.region = :region OR h.region IS NULL) AND " +
           "h.holidayDate BETWEEN :startDate AND :endDate")
    List<HolidayEntry> findApplicableHolidays(
            @Param("facilityId") Long facilityId,
            @Param("region") String region,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    List<HolidayEntry> findByFacilityIdAndRegionAndHolidayDate(Long facilityId, String region, LocalDate holidayDate);
}