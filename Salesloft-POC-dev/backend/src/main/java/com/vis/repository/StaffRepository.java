package com.vis.repository;

import com.vis.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {

    List<Staff> findByFacilityId(Long facilityId);

    List<Staff> findByFacilityIdAndIsActive(Long facilityId, Boolean isActive);

    Optional<Staff> findByFacilityIdAndId(Long facilityId, Long id);

    @Query("SELECT s FROM Staff s WHERE s.facilityId = :facilityId " +
           "AND s.isActive = true " +
           "AND (:status IS NULL OR s.employmentStatus = :status) " +
           "AND (:search IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(s.contact) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Staff> findByFacilityIdWithFilters(
            @Param("facilityId") Long facilityId,
            @Param("status") String status,
            @Param("search") String search
    );
}