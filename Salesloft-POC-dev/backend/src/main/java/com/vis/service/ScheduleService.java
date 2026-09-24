package com.vis.service;

import com.vis.dto.ScheduleResponseDTO;
import com.vis.dto.ShiftDetailDTO;
import com.vis.exception.ForbiddenException;
import com.vis.exception.UnauthorizedException;
import com.vis.model.RosterAssignment;
import com.vis.model.ShiftAssignment;
import com.vis.model.Staff;
import com.vis.repository.RosterAssignmentRepository;
import com.vis.repository.ShiftAssignmentRepository;
import com.vis.repository.StaffMemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final StaffMemberRepository staffMemberRepository;
    private final RosterAssignmentRepository rosterAssignmentRepository;
    private final ShiftAssignmentRepository shiftAssignmentRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    @Transactional(readOnly = true)
    public ScheduleResponseDTO getMyUpcomingShifts(String username, LocalDate startDate, LocalDate endDate) {
        log.info("Retrieving upcoming shifts for user: {}", username);

        if (username == null || username.trim().isEmpty()) {
            throw new UnauthorizedException("User is not authenticated");
        }

        Staff staff = staffMemberRepository.findByUsername(username)
                .orElseThrow(() -> new ForbiddenException("User is not associated with a staff member"));

        if (!Boolean.TRUE.equals(staff.getIsActive())) {
            throw new ForbiddenException("Staff member is not active");
        }

        LocalDate effectiveStartDate = startDate != null ? startDate : LocalDate.now().minusWeeks(1);
        LocalDate effectiveEndDate = endDate != null ? endDate : effectiveStartDate.plusWeeks(6);

        List<ShiftDetailDTO> shifts = new ArrayList<>();
        try {
            List<RosterAssignment> rosterAssignments = rosterAssignmentRepository
                    .findPublishedAssignmentsByStaffAndDateRange(
                            staff.getId(),
                            effectiveStartDate,
                            effectiveEndDate
                    );

            shifts = rosterAssignments.stream()
                    .map(assignment -> mapToShiftDetailDTO(assignment, staff))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("Failed to retrieve published roster assignments for staff id {}: {}", staff.getId(), e.getMessage());
        }

        LocalDateTime startDateTime = effectiveStartDate.atStartOfDay();
        LocalDateTime endDateTime = effectiveEndDate.atTime(23, 59, 59);

        List<ShiftAssignment> shiftAssignments = shiftAssignmentRepository.findByStaffIdAndDateRange(
                staff.getId(),
                startDateTime,
                endDateTime
        );

        List<ShiftDetailDTO> directShifts = shiftAssignments.stream()
                .map(assignment -> mapShiftAssignmentToDTO(assignment, staff))
                .toList();

        List<ShiftDetailDTO> combinedShifts = new ArrayList<>(shifts);
        combinedShifts.addAll(directShifts);

        return ScheduleResponseDTO.builder()
                .shifts(combinedShifts)
                .totalCount(combinedShifts.size())
                .dateRangeStart(effectiveStartDate.format(DATE_FORMATTER))
                .dateRangeEnd(effectiveEndDate.format(DATE_FORMATTER))
                .build();
    }

    private ShiftDetailDTO mapToShiftDetailDTO(RosterAssignment assignment, Staff staff) {
        LocalDate assignDate = assignment.getAssignmentDate() != null ? assignment.getAssignmentDate() : LocalDate.now();
        return ShiftDetailDTO.builder()
                .shiftId(String.valueOf(assignment.getAssignmentId()))
                .date(assignDate.format(DATE_FORMATTER))
                .startTime(assignment.getStartTime() != null ? assignDate.atTime(assignment.getStartTime()).toString() : LocalDateTime.now().toString())
                .endTime(assignment.getEndTime() != null ? assignDate.atTime(assignment.getEndTime()).toString() : LocalDateTime.now().toString())
                .role(staff.getRole() != null ? staff.getRole() : "N/A")
                .location("TBD")
                .rosterWeekId(String.valueOf(assignment.getRosterId()))
                .publishedAt(assignment.getCreatedAt() != null ? assignment.getCreatedAt().toString() : Instant.now().toString())
                .additionalDetails(new HashMap<>())
                .build();
    }

    private ShiftDetailDTO mapShiftAssignmentToDTO(ShiftAssignment assignment, Staff staff) {
        return ShiftDetailDTO.builder()
                .shiftId(String.valueOf(assignment.getId()))
                .date(assignment.getStartTime().toLocalDate().format(DATE_FORMATTER))
                .startTime(assignment.getStartTime() != null ? assignment.getStartTime().toString() : LocalDateTime.now().toString())
                .endTime(assignment.getEndTime() != null ? assignment.getEndTime().toString() : LocalDateTime.now().toString())
                .role(staff.getRole() != null ? staff.getRole() : "N/A")
                .location("Facility " + assignment.getFacilityId())
                .rosterWeekId(assignment.getWeeklyRosterId() != null ? String.valueOf(assignment.getWeeklyRosterId()) : "N/A")
                .publishedAt(assignment.getCreatedAt() != null ? assignment.getCreatedAt().toString() : Instant.now().toString())
                .additionalDetails(new HashMap<>())
                .build();
    }
}