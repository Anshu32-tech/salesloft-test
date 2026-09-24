package com.vis.roster.repository;

import com.vis.roster.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("rosterStaffRepository")
public interface StaffRepository extends JpaRepository<Staff, Long> {

    @Query("SELECT s FROM RosterStaff s WHERE s.deletedAt IS NULL ORDER BY s.name ASC")
    List<Staff> findAllActiveStaff();
}
