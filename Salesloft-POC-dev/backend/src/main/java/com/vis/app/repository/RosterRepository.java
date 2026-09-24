package com.vis.app.repository;

import com.vis.app.model.Roster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository("appRosterRepository")
public interface RosterRepository extends JpaRepository<Roster, Long> {

    @Query("SELECT DISTINCT r FROM AppRoster r " +
           "LEFT JOIN FETCH r.assignments a " +
           "LEFT JOIN FETCH a.staff s " +
           "WHERE r.id = :rosterId")
    Optional<Roster> findByIdWithAssignmentsAndStaff(@Param("rosterId") Long rosterId);
}
