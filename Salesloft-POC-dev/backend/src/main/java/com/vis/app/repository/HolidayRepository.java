package com.vis.app.repository;

import com.vis.app.model.HolidayEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HolidayRepository extends JpaRepository<HolidayEntry, Long> {

    @Query("SELECT h FROM AppHolidayEntry h WHERE " +
           "(:facilityId IS NULL OR h.facilityId = :facilityId) AND " +
           "(:region IS NULL OR h.region = :region) AND " +
           "(:dateFrom IS NULL OR h.date >= :dateFrom) AND " +
           "(:dateTo IS NULL OR h.date <= :dateTo)")
    Page<HolidayEntry> findByFilters(
            @Param("facilityId") Long facilityId,
            @Param("region") String region,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo,
            Pageable pageable);

    @Query("SELECT h FROM AppHolidayEntry h WHERE " +
           "(:facilityId IS NULL OR h.facilityId = :facilityId) AND " +
           "(:region IS NULL OR h.region = :region) AND " +
           "(:dateFrom IS NULL OR h.date >= :dateFrom) AND " +
           "(:dateTo IS NULL OR h.date <= :dateTo) AND " +
           "h.effectiveFrom <= :effectiveOn AND " +
           "(h.effectiveTo IS NULL OR h.effectiveTo >= :effectiveOn)")
    Page<HolidayEntry> findByEffectiveDate(
            @Param("facilityId") Long facilityId,
            @Param("region") String region,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo,
            @Param("effectiveOn") LocalDate effectiveOn,
            Pageable pageable);

    @Query("SELECT h FROM AppHolidayEntry h WHERE " +
           "h.facilityId = :facilityId AND " +
           "h.region = :region AND " +
           "h.date = :date AND " +
           "h.effectiveFrom = :effectiveFrom")
    List<HolidayEntry> findDuplicates(
            @Param("facilityId") Long facilityId,
            @Param("region") String region,
            @Param("date") LocalDate date,
            @Param("effectiveFrom") LocalDate effectiveFrom);
}
