package com.vis.service;

import com.vis.dto.*;
import com.vis.exception.EntityNotFoundException;
import com.vis.exception.OverlapException;
import com.vis.model.ShiftAssignment;
import com.vis.repository.ShiftAssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShiftAssignmentService {

    private final ShiftAssignmentRepository shiftAssignmentRepository;

    @Transactional
    public ShiftAssignmentResponse createShift(ShiftAssignmentRequest request) {
        log.info("Creating shift for staff {} at facility {}", request.getStaffId(), request.getFacilityId());

        validateShiftTimes(request.getStartTime(), request.getEndTime());

        List<ShiftAssignment> overlappingShifts = shiftAssignmentRepository.findOverlappingShifts(
                request.getStaffId(),
                request.getStartTime(),
                request.getEndTime()
        );

        if (!overlappingShifts.isEmpty()) {
            throw new OverlapException(
                    String.format("Overlapping shift detected for staff %d between %s and %s",
                            request.getStaffId(), request.getStartTime(), request.getEndTime())
            );
        }

        ShiftAssignment shift = ShiftAssignment.builder()
                .staffId(request.getStaffId())
                .facilityId(request.getFacilityId())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .shiftType(request.getShiftType())
                .build();

        ShiftAssignment savedShift = shiftAssignmentRepository.save(shift);
        log.info("Shift created successfully with ID {}", savedShift.getId());

        return mapToResponse(savedShift);
    }

    @Transactional
    public ShiftAssignmentResponse updateShift(Long id, ShiftAssignmentRequest request) {
        log.info("Updating shift {} for staff {}", id, request.getStaffId());

        ShiftAssignment existingShift = shiftAssignmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Shift not found with ID: " + id));

        validateShiftTimes(request.getStartTime(), request.getEndTime());

        List<ShiftAssignment> overlappingShifts = shiftAssignmentRepository.findOverlappingShiftsExcludingId(
                request.getStaffId(),
                request.getStartTime(),
                request.getEndTime(),
                id
        );

        if (!overlappingShifts.isEmpty()) {
            throw new OverlapException(
                    String.format("Overlapping shift detected for staff %d between %s and %s",
                            request.getStaffId(), request.getStartTime(), request.getEndTime())
            );
        }

        existingShift.setStaffId(request.getStaffId());
        existingShift.setFacilityId(request.getFacilityId());
        existingShift.setStartTime(request.getStartTime());
        existingShift.setEndTime(request.getEndTime());
        existingShift.setShiftType(request.getShiftType());

        ShiftAssignment updatedShift = shiftAssignmentRepository.save(existingShift);
        log.info("Shift {} updated successfully", id);

        return mapToResponse(updatedShift);
    }

    @Transactional
    public void deleteShift(Long id) {
        log.info("Deleting shift {}", id);

        ShiftAssignment shift = shiftAssignmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Shift not found with ID: " + id));

        shiftAssignmentRepository.delete(shift);
        log.info("Shift {} deleted successfully", id);
    }

    @Transactional(readOnly = true)
    public ShiftDetailResponse getShiftById(Long id) {
        log.info("Retrieving shift {}", id);

        ShiftAssignment shift = shiftAssignmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Shift not found with ID: " + id));

        return mapToDetailResponse(shift);
    }

    @Transactional(readOnly = true)
    public ShiftListResponse getShifts(Long facilityId, Long staffId, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Retrieving shifts with filters - facility: {}, staff: {}, startDate: {}, endDate: {}",
                facilityId, staffId, startDate, endDate);

        List<ShiftAssignment> shifts = shiftAssignmentRepository.findByFilters(
                facilityId, staffId
        );

        if (startDate != null) {
            shifts = shifts.stream().filter(s -> s.getStartTime() != null && !s.getStartTime().isBefore(startDate)).collect(Collectors.toList());
        }
        if (endDate != null) {
            shifts = shifts.stream().filter(s -> s.getEndTime() != null && !s.getEndTime().isAfter(endDate)).collect(Collectors.toList());
        }

        List<ShiftDetailResponse> shiftDetails = shifts.stream()
                .map(this::mapToDetailResponse)
                .collect(Collectors.toList());

        return ShiftListResponse.builder()
                .shifts(shiftDetails)
                .totalCount(shiftDetails.size())
                .build();
    }

    private void validateShiftTimes(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.isAfter(endTime) || startTime.isEqual(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
    }

    private ShiftAssignmentResponse mapToResponse(ShiftAssignment shift) {
        return ShiftAssignmentResponse.builder()
                .id(shift.getId())
                .staffId(shift.getStaffId())
                .startTime(shift.getStartTime())
                .endTime(shift.getEndTime())
                .shiftType(shift.getShiftType())
                .facilityId(shift.getFacilityId())
                .createdAt(shift.getCreatedAt())
                .updatedAt(shift.getUpdatedAt())
                .build();
    }

    private ShiftDetailResponse mapToDetailResponse(ShiftAssignment shift) {
        return ShiftDetailResponse.builder()
                .id(shift.getId())
                .staffId(shift.getStaffId())
                .staffName("Staff " + shift.getStaffId())
                .startTime(shift.getStartTime())
                .endTime(shift.getEndTime())
                .shiftType(shift.getShiftType())
                .facilityId(shift.getFacilityId())
                .facilityName("Facility " + shift.getFacilityId())
                .build();
    }
}