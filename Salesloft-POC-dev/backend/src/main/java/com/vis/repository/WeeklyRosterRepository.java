package com.vis.repository;

import com.vis.model.WeeklyRoster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface WeeklyRosterRepository extends JpaRepository<WeeklyRoster, Long> {

    Optional<WeeklyRoster> findByFacilityIdAndWeekStartDate(Long facilityId, LocalDate weekStartDate);

    List<WeeklyRoster> findByFacilityIdAndStatus(Long facilityId, String status);

    List<WeeklyRoster> findByFacilityIdAndWeekStartDateBetween(
            Long facilityId, 
            LocalDate startDate, 
            LocalDate endDate
    );

    default Optional<WeeklyRoster> findByWeekIdentifierAndFacilityId(String weekIdentifier, Long facilityId) {
        try {
            LocalDate startDate;
            if (weekIdentifier != null && weekIdentifier.matches("\\d{4}-W\\d{2}")) {
                int year = Integer.parseInt(weekIdentifier.substring(0, 4));
                int week = Integer.parseInt(weekIdentifier.substring(6, 8));
                startDate = LocalDate.now().withYear(year)
                        .with(java.time.temporal.WeekFields.ISO.weekOfYear(), week)
                        .with(java.time.temporal.WeekFields.ISO.dayOfWeek(), 1);
            } else {
                startDate = LocalDate.parse(weekIdentifier);
            }
            return findByFacilityIdAndWeekStartDate(facilityId, startDate);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}