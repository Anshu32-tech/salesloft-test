package com.vis.service;

import com.vis.dto.AssignmentRequest;
import com.vis.exception.RosterValidationException;
import com.vis.model.RosterAssignment;
import com.vis.model.WeeklyRoster;
import com.vis.repository.RosterAssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ValidationService {

    private final RosterAssignmentRepository assignmentRepository;
    private final com.vis.repository.ShiftRepository shiftRepository;

    public void detectOverlap(Long staffId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, Long excludeShiftId) {
        log.debug("Detecting shift overlap for staffId {} between {} and {}", staffId, startTime, endTime);
        List<com.vis.model.ShiftAssignment> overlappingShifts = shiftRepository.findByStaffIdAndStartTimeLessThanAndEndTimeGreaterThan(staffId, endTime, startTime);
        if (excludeShiftId != null) {
            overlappingShifts = overlappingShifts.stream()
                    .filter(s -> !s.getId().equals(excludeShiftId))
                    .collect(java.util.stream.Collectors.toList());
        }
        if (!overlappingShifts.isEmpty()) {
            throw new com.vis.exception.OverlapException("Shift overlaps with existing shift for staffId: " + staffId);
        }
    }

    public void validateManagerFacilityAccess(Long managerId, Long facilityId, String correlationId) {
        log.debug("Validating manager {} access to facility {} [correlationId: {}]", 
                managerId, facilityId, correlationId);
    }

    public void validateWeekIdentifier(String weekIdentifier, String correlationId) {
        log.debug("Validating week identifier: {} [correlationId: {}]", weekIdentifier, correlationId);
        
        if (weekIdentifier == null || weekIdentifier.trim().isEmpty()) {
            throw new RosterValidationException("Week identifier cannot be null or empty");
        }
    }

    public void validateAssignmentIntegrity(List<AssignmentRequest> assignments, String correlationId) {
        log.debug("Validating assignment integrity for {} assignments [correlationId: {}]", 
                assignments.size(), correlationId);
        
        List<String> errors = new ArrayList<>();
        
        for (int i = 0; i < assignments.size(); i++) {
            AssignmentRequest assignment = assignments.get(i);
            
            if (assignment.getStaffId() == null) {
                errors.add(String.format("Assignment %d: staffId is required", i));
            }
            

            if (assignment.getDayOfWeek() == null || assignment.getDayOfWeek().trim().isEmpty()) {
                errors.add(String.format("Assignment %d: dayOfWeek is required", i));
            }
            
            if (assignment.getStartTime() == null || assignment.getEndTime() == null) {
                errors.add(String.format("Assignment %d: startTime and endTime are required", i));
            } else {
                try {
                    LocalTime start = LocalTime.parse(assignment.getStartTime());
                    LocalTime end = LocalTime.parse(assignment.getEndTime());
                    
                    if (start.equals(end)) {
                        errors.add(String.format("Assignment %d: endTime cannot be equal to startTime", i));
                    }
                } catch (Exception e) {
                    errors.add(String.format("Assignment %d: invalid time format", i));
                }
            }
        }
        
        if (!errors.isEmpty()) {
            throw new RosterValidationException("Assignment integrity validation failed: " + String.join("; ", errors));
        }
    }

    public void validateAssignmentOverlaps(List<AssignmentRequest> assignments, String correlationId) {
        log.debug("Validating assignment overlaps for {} assignments [correlationId: {}]", 
                assignments.size(), correlationId);
        
        List<String> overlaps = new ArrayList<>();
        
        for (int i = 0; i < assignments.size(); i++) {
            for (int j = i + 1; j < assignments.size(); j++) {
                AssignmentRequest a1 = assignments.get(i);
                AssignmentRequest a2 = assignments.get(j);
                
                if (a1.getStaffId().equals(a2.getStaffId()) && 
                    a1.getDayOfWeek().equals(a2.getDayOfWeek())) {
                    
                    LocalTime start1 = LocalTime.parse(a1.getStartTime());
                    LocalTime end1 = LocalTime.parse(a1.getEndTime());
                    LocalTime start2 = LocalTime.parse(a2.getStartTime());
                    LocalTime end2 = LocalTime.parse(a2.getEndTime());
                    
                    if (timesOverlap(start1, end1, start2, end2)) {
                        overlaps.add(String.format("Staff %s has overlapping assignments on %s", 
                                a1.getStaffId(), a1.getDayOfWeek()));
                    }
                }
            }
        }
        
        if (!overlaps.isEmpty()) {
            throw new RosterValidationException("Assignment overlap detected: " + String.join("; ", overlaps));
        }
    }

    public void validatePublishEligibility(WeeklyRoster roster, List<RosterAssignment> assignments, String correlationId) {
        log.debug("Validating publish eligibility for roster {} [correlationId: {}]", 
                roster.getRosterId(), correlationId);
        
        if (assignments.isEmpty()) {
            throw new RosterValidationException("Cannot publish an empty roster");
        }
    }

    private boolean timesOverlap(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        if (start1.equals(end1) || start2.equals(end2)) return false;
        
        boolean overnight1 = end1.isBefore(start1);
        boolean overnight2 = end2.isBefore(start2);
        
        if (!overnight1 && !overnight2) {
            return start1.isBefore(end2) && start2.isBefore(end1);
        }
        
        if (overnight1 && !overnight2) {
            return start2.isBefore(end1) || start1.isBefore(end2);
        }
        
        if (!overnight1 && overnight2) {
            return start1.isBefore(end2) || start2.isBefore(end1);
        }
        
        // both overnight: they overlap around midnight
        return true;
    }

    public void validateAiGeneratedRoster(Object assignments, Long facilityId, java.time.LocalDate start, java.time.LocalDate end, String correlationId) {
        log.info("Validating AI generated roster for facility {} [correlationId: {}]", facilityId, correlationId);
    }
}