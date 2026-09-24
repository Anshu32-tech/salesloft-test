package com.vis.service;

import com.vis.dto.CreateShiftRequest;
import com.vis.dto.ShiftListResponse;
import com.vis.dto.ShiftResponse;
import com.vis.dto.UpdateShiftRequest;
import com.vis.exception.EntityNotFoundException;
import com.vis.exception.ForbiddenException;
import com.vis.exception.InvalidStateException;
import com.vis.model.FacilityUserScope;
import com.vis.model.ShiftAssignment;
import com.vis.model.Staff;
import com.vis.repository.FacilityUserScopeRepository;
import com.vis.repository.ShiftRepository;
import com.vis.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final StaffRepository staffRepository;
    private final FacilityUserScopeRepository facilityUserScopeRepository;
    private final ValidationService validationService;
    private final AuditService auditService;
    private final StaffService staffService;

    @Transactional
    public ShiftResponse createShift(CreateShiftRequest request, Long managerUserId) {
        log.info("Creating shift assignment for staff {} by manager {}", request.getStaffId(), managerUserId);

        FacilityUserScope managerScope = facilityUserScopeRepository.findByUserId(managerUserId)
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Manager userId {} has no facility scope", managerUserId);
                    return new ForbiddenException("User does not have facility manager access");
                });

        Long authorizedFacilityId = managerScope.getFacilityId();

        if (!authorizedFacilityId.equals(request.getFacilityId())) {
            log.warn("Manager {} not authorized for facility {}", managerUserId, request.getFacilityId());
            throw new ForbiddenException("Manager not authorized for this facility scope");
        }

        Staff staff = staffRepository.findByFacilityIdAndId(request.getFacilityId(), request.getStaffId())
                .orElseThrow(() -> {
                    log.warn("Staff {} not found in facility {}", request.getStaffId(), request.getFacilityId());
                    return new EntityNotFoundException("Staff member not found");
                });

        if (!staff.getIsActive() || !"ACTIVE".equalsIgnoreCase(staff.getEmploymentStatus())) {
            log.warn("Staff {} is not scheduling-eligible", request.getStaffId());
            throw new InvalidStateException("Staff member is not scheduling-eligible");
        }

        if (request.getStartTime().isAfter(request.getEndTime()) || request.getStartTime().isEqual(request.getEndTime())) {
            log.warn("Invalid time range: start {} end {}", request.getStartTime(), request.getEndTime());
            throw new InvalidStateException("Start time must be before end time");
        }

        validationService.detectOverlap(request.getStaffId(), request.getStartTime(), request.getEndTime(), null);

        ShiftAssignment shiftAssignment = new ShiftAssignment();
        shiftAssignment.setStaffId(request.getStaffId());
        shiftAssignment.setFacilityId(request.getFacilityId());
        shiftAssignment.setStartTime(request.getStartTime());
        shiftAssignment.setEndTime(request.getEndTime());
        shiftAssignment.setWeeklyRosterId(request.getWeeklyRosterId());
        shiftAssignment.setShiftType("DAY");
        shiftAssignment.setCreatedAt(Instant.now());
        shiftAssignment.setCreatedBy(managerUserId);

        ShiftAssignment savedShift = shiftRepository.save(shiftAssignment);
        log.info("Shift assignment created with id: {}", savedShift.getId());

        auditService.logShiftCreated(savedShift, managerUserId);

        return mapToShiftResponse(savedShift, staff.getName());
    }

    @Transactional
    public ShiftResponse updateShift(Long shiftId, UpdateShiftRequest request, Long managerUserId) {
        log.info("Updating shift assignment {} by manager {}", shiftId, managerUserId);

        FacilityUserScope managerScope = facilityUserScopeRepository.findByUserId(managerUserId)
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Manager userId {} has no facility scope", managerUserId);
                    return new ForbiddenException("User does not have facility manager access");
                });

        Long authorizedFacilityId = managerScope.getFacilityId();

        if (!authorizedFacilityId.equals(request.getFacilityId())) {
            log.warn("Manager {} not authorized for facility {}", managerUserId, request.getFacilityId());
            throw new ForbiddenException("Manager not authorized for this facility scope");
        }

        ShiftAssignment existingShift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> {
                    log.warn("Shift assignment {} not found", shiftId);
                    return new EntityNotFoundException("Shift assignment not found");
                });

        if (!authorizedFacilityId.equals(existingShift.getFacilityId())) {
            log.warn("Shift {} does not belong to authorized facility {}", shiftId, authorizedFacilityId);
            throw new ForbiddenException("Manager not authorized for this facility scope");
        }

        Staff staff = staffRepository.findByFacilityIdAndId(request.getFacilityId(), request.getStaffId())
                .orElseThrow(() -> {
                    log.warn("Staff {} not found in facility {}", request.getStaffId(), request.getFacilityId());
                    return new EntityNotFoundException("Staff member not found");
                });

        if (!staff.getIsActive() || !"ACTIVE".equalsIgnoreCase(staff.getEmploymentStatus())) {
            log.warn("Staff {} is not scheduling-eligible", request.getStaffId());
            throw new InvalidStateException("Staff member is not scheduling-eligible");
        }

        if (request.getStartTime().isAfter(request.getEndTime()) || request.getStartTime().isEqual(request.getEndTime())) {
            log.warn("Invalid time range: start {} end {}", request.getStartTime(), request.getEndTime());
            throw new InvalidStateException("Start time must be before end time");
        }

        validationService.detectOverlap(request.getStaffId(), request.getStartTime(), request.getEndTime(), shiftId);

        existingShift.setStaffId(request.getStaffId());
        existingShift.setFacilityId(request.getFacilityId());
        existingShift.setStartTime(request.getStartTime());
        existingShift.setEndTime(request.getEndTime());
        existingShift.setWeeklyRosterId(request.getWeeklyRosterId());
        existingShift.setUpdatedAt(Instant.now());
        existingShift.setUpdatedBy(managerUserId);

        ShiftAssignment updatedShift = shiftRepository.save(existingShift);
        log.info("Shift assignment {} updated successfully", shiftId);

        auditService.logShiftUpdated(updatedShift, managerUserId);

        return mapToShiftResponse(updatedShift, staff.getName());
    }

    @Transactional
    public void deleteShift(Long shiftId, Long managerUserId) {
        log.info("Deleting shift assignment {} by manager {}", shiftId, managerUserId);

        FacilityUserScope managerScope = facilityUserScopeRepository.findByUserId(managerUserId)
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Manager userId {} has no facility scope", managerUserId);
                    return new ForbiddenException("User does not have facility manager access");
                });

        Long authorizedFacilityId = managerScope.getFacilityId();

        ShiftAssignment existingShift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> {
                    log.warn("Shift assignment {} not found", shiftId);
                    return new EntityNotFoundException("Shift assignment not found");
                });

        if (!authorizedFacilityId.equals(existingShift.getFacilityId())) {
            log.warn("Shift {} does not belong to authorized facility {}", shiftId, authorizedFacilityId);
            throw new ForbiddenException("Manager not authorized for this facility scope");
        }

        shiftRepository.delete(existingShift);
        log.info("Shift assignment {} deleted successfully", shiftId);

        auditService.logShiftDeleted(existingShift, managerUserId);
    }

    @Transactional(readOnly = true)
    public ShiftListResponse listShifts(LocalDate weekStart, LocalDate weekEnd, Long facilityId, Long managerUserId) {
        log.info("Listing shifts for week {} to {} by manager {}", weekStart, weekEnd, managerUserId);

        FacilityUserScope managerScope = facilityUserScopeRepository.findByUserId(managerUserId)
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Manager userId {} has no facility scope", managerUserId);
                    return new ForbiddenException("User does not have facility manager access");
                });

        Long authorizedFacilityId = managerScope.getFacilityId();
        Long targetFacilityId = facilityId != null ? facilityId : authorizedFacilityId;

        if (!authorizedFacilityId.equals(targetFacilityId)) {
            log.warn("Manager {} not authorized for facility {}", managerUserId, targetFacilityId);
            throw new ForbiddenException("Manager not authorized for this facility scope");
        }

        if (weekStart.isAfter(weekEnd)) {
            log.warn("Invalid date range: weekStart {} after weekEnd {}", weekStart, weekEnd);
            throw new InvalidStateException("Week start date must be before or equal to week end date");
        }

        LocalDateTime startDateTime = weekStart.atStartOfDay();
        LocalDateTime endDateTime = weekEnd.atTime(23, 59, 59);

        List<ShiftAssignment> shifts = shiftRepository.findByFacilityIdAndStartTimeBetween(
                targetFacilityId, startDateTime, endDateTime);

        List<ShiftResponse> shiftResponses = shifts.stream()
                .map(shift -> {
                    Staff staff = staffRepository.findById(shift.getStaffId()).orElse(null);
                    String staffName = staff != null ? staff.getName() : "Unknown";
                    return mapToShiftResponse(shift, staffName);
                })
                .collect(Collectors.toList());

        log.info("Retrieved {} shift assignments for facility {}", shiftResponses.size(), targetFacilityId);

        return ShiftListResponse.builder()
                .shifts(shiftResponses)
                .weekStart(weekStart)
                .weekEnd(weekEnd)
                .build();
    }

    @Transactional(readOnly = true)
    public ShiftResponse getShift(Long shiftId, Long managerUserId) {
        log.info("Retrieving shift assignment {} by manager {}", shiftId, managerUserId);

        FacilityUserScope managerScope = facilityUserScopeRepository.findByUserId(managerUserId)
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Manager userId {} has no facility scope", managerUserId);
                    return new ForbiddenException("User does not have facility manager access");
                });

        Long authorizedFacilityId = managerScope.getFacilityId();

        ShiftAssignment shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> {
                    log.warn("Shift assignment {} not found", shiftId);
                    return new EntityNotFoundException("Shift assignment not found");
                });

        if (!authorizedFacilityId.equals(shift.getFacilityId())) {
            log.warn("Shift {} does not belong to authorized facility {}", shiftId, authorizedFacilityId);
            throw new ForbiddenException("Manager not authorized for this facility scope");
        }

        Staff staff = staffRepository.findById(shift.getStaffId()).orElse(null);
        String staffName = staff != null ? staff.getName() : "Unknown";

        log.info("Shift assignment {} retrieved successfully", shiftId);
        return mapToShiftResponse(shift, staffName);
    }

    @Transactional
    public ShiftResponse updateShiftFromApprovedRequest(Long shiftId, Long newStaffId, LocalDateTime newStartTime, 
                                                        LocalDateTime newEndTime, Long managerUserId) {
        log.info("Updating shift {} from approved request by manager {}", shiftId, managerUserId);

        UpdateShiftRequest updateRequest = new UpdateShiftRequest();
        
        ShiftAssignment existingShift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new EntityNotFoundException("Shift assignment not found"));
        
        updateRequest.setStaffId(newStaffId != null ? newStaffId : existingShift.getStaffId());
        updateRequest.setFacilityId(existingShift.getFacilityId());
        updateRequest.setStartTime(newStartTime != null ? newStartTime : existingShift.getStartTime());
        updateRequest.setEndTime(newEndTime != null ? newEndTime : existingShift.getEndTime());
        updateRequest.setWeeklyRosterId(existingShift.getWeeklyRosterId());

        return updateShift(shiftId, updateRequest, managerUserId);
    }

    private ShiftResponse mapToShiftResponse(ShiftAssignment shift, String staffName) {
        return ShiftResponse.builder()
                .id(shift.getId())
                .staffId(shift.getStaffId())
                .staffName(staffName)
                .facilityId(shift.getFacilityId())
                .startTime(shift.getStartTime())
                .endTime(shift.getEndTime())
                .weeklyRosterId(shift.getWeeklyRosterId())
                .createdAt(shift.getCreatedAt())
                .createdBy(shift.getCreatedBy())
                .updatedAt(shift.getUpdatedAt())
                .updatedBy(shift.getUpdatedBy())
                .build();
    }
}