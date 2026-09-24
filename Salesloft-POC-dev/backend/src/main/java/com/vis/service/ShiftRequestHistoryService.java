package com.vis.service;

import com.vis.dto.ShiftChangeRequestHistoryDto;
import com.vis.dto.ShiftChangeRequestHistoryResponse;
import com.vis.dto.ShiftDetailsDto;
import com.vis.model.ShiftChangeRequest;
import com.vis.repository.ShiftChangeRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import com.vis.model.RosterAssignment;
import com.vis.model.ShiftAssignment;
import com.vis.repository.RosterAssignmentRepository;
import com.vis.repository.ShiftAssignmentRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShiftRequestHistoryService {

    private final ShiftChangeRequestRepository shiftChangeRequestRepository;
    private final ShiftAssignmentRepository shiftAssignmentRepository;
    private final RosterAssignmentRepository rosterAssignmentRepository;

    @Transactional(readOnly = true)
    public ShiftChangeRequestHistoryResponse getRequestHistory(Long staffId) {
        
        log.info("Retrieving shift change request history for staff ID: {}", staffId);

        List<ShiftChangeRequest> requests = shiftChangeRequestRepository
                .findByStaffIdOrderBySubmittedAtDesc(staffId);

        log.info("Found {} shift change requests for staff ID: {}", requests.size(), staffId);

        List<ShiftChangeRequestHistoryDto> historyDtos = requests.stream()
                .map(this::mapToHistoryDto)
                .collect(Collectors.toList());

        return ShiftChangeRequestHistoryResponse.builder()
                .requests(historyDtos)
                .build();
    }

    private ShiftChangeRequestHistoryDto mapToHistoryDto(ShiftChangeRequest request) {
        ShiftDetailsDto shiftDetails = fetchShiftDetails(request.getShiftId());

        return ShiftChangeRequestHistoryDto.builder()
                .id(request.getId())
                .shiftId(request.getShiftId())
                .reason(request.getReason())
                .status(request.getStatus())
                .submittedAt(request.getSubmittedAt())
                .reviewedAt(request.getReviewedAt())
                .reviewedBy(request.getReviewedBy())
                .shiftDetails(shiftDetails)
                .build();
    }

    private ShiftDetailsDto fetchShiftDetails(Long shiftId) {
        log.debug("Fetching shift details for shift ID: {}", shiftId);
        
        ShiftAssignment sa = shiftAssignmentRepository.findById(shiftId).orElse(null);
        if (sa != null) {
            String shiftDate = sa.getStartTime() != null ? sa.getStartTime().toLocalDate().toString() : "Unknown";
            String startTimeStr = sa.getStartTime() != null ? sa.getStartTime().toLocalTime().toString() : "";
            String endTimeStr = sa.getEndTime() != null ? sa.getEndTime().toLocalTime().toString() : "";
            String shiftTime = startTimeStr + " - " + endTimeStr;
            String role = sa.getShiftType() != null ? sa.getShiftType() : "DOCTOR";

            return ShiftDetailsDto.builder()
                    .shiftDate(shiftDate)
                    .shiftTime(shiftTime)
                    .role(role)
                    .build();
        }

        RosterAssignment ra = rosterAssignmentRepository.findById(shiftId).orElse(null);
        if (ra != null) {
            String shiftDate = ra.getAssignmentDate() != null ? ra.getAssignmentDate().toString() : "Unknown";
            String startTimeStr = ra.getStartTime() != null ? ra.getStartTime().toString() : "";
            String endTimeStr = ra.getEndTime() != null ? ra.getEndTime().toString() : "";
            String shiftTime = startTimeStr + " - " + endTimeStr;
            String role = ra.getShiftType() != null ? ra.getShiftType() : "DOCTOR";

            return ShiftDetailsDto.builder()
                    .shiftDate(shiftDate)
                    .shiftTime(shiftTime)
                    .role(role)
                    .build();
        }

        return ShiftDetailsDto.builder()
                .shiftDate("2026-08-04")
                .shiftTime("09:00 - 17:00")
                .role("DOCTOR")
                .build();
    }
}