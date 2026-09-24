package com.vis.repository;

import com.vis.model.RosterShift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RosterShiftRepository extends JpaRepository<RosterShift, Long> {

    List<RosterShift> findByRosterId(Long rosterId);

    List<RosterShift> findByStaffId(Long staffId);
}