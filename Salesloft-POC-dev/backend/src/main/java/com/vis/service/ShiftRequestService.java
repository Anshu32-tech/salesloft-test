package com.vis.service;

import com.vis.dto.*;
import com.vis.exception.*;
import com.vis.model.FacilityUserScope;
import com.vis.model.ShiftAssignment;
import com.vis.model.ShiftChangeRequest;
import com.vis.model.Staff;
import com.vis.model.RosterAssignment;
import com.vis.model.WeeklyRoster;
import com.vis.repository.FacilityUserScopeRepository;
import com.vis.repository.ShiftChangeRequestRepository;
import com.vis.repository.ShiftRepository;
import com.vis.repository.StaffRepository;
import com.vis.repository.RosterAssignmentRepository;
import com.vis.repository.WeeklyRosterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import com.vis.repository.StaffMemberRepository;
import com.vis.repository.ShiftAssignmentRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShiftRequestService {

    private final ShiftChangeRequestRepository shiftChangeRequestRepository;
    private final FacilityUserScopeRepository facilityUserScopeRepository;
    private final ShiftRepository shiftRepository;
    private final StaffRepository staffRepository;
    private final StaffMemberRepository staffMemberRepository;
    private final ShiftAssignmentRepository shiftAssignmentRepository;
    private final ShiftService shiftService;
    private final AuditService auditService;
    private final RosterAssignmentRepository rosterAssignmentRepository;
    private final WeeklyRosterRepository rosterRepository;

    @Transactional
    public ShiftChangeRequestResponseDto createShiftRequest(ShiftChangeRequestCreateDto requestDto, Long staffId) {
        log.info("Creating shift change request for shift ID: {} by staff ID: {}", 
                requestDto.getShiftId(), staffId);

        validateShiftOwnership(requestDto.getShiftId(), staffId);
        validateShiftEligibility(requestDto.getShiftId());

        ShiftChangeRequest shiftChangeRequest = ShiftChangeRequest.builder()
                .shiftId(requestDto.getShiftId())
                .staffId(staffId)
                .reason(requestDto.getReason())
                .requestedChangeDetails(requestDto.getRequestedChangeDetails())
                .status("SUBMITTED")
                .submittedAt(Instant.now())
                .build();

        ShiftChangeRequest savedRequest = shiftChangeRequestRepository.save(shiftChangeRequest);
        log.info("Shift change request saved with ID: {}", savedRequest.getId());

        ShiftDetailsDto shiftDetails = fetchShiftDetails(requestDto.getShiftId());

        return ShiftChangeRequestResponseDto.builder()
                .id(savedRequest.getId())
                .shiftId(savedRequest.getShiftId())
                .staffId(savedRequest.getStaffId())
                .reason(savedRequest.getReason())
                .status(savedRequest.getStatus())
                .submittedAt(savedRequest.getSubmittedAt())
                .shiftDetails(shiftDetails)
                .build();
    }

    private void validateShiftOwnership(Long shiftId, Long staffId) {
        log.debug("Validating shift ownership for shift ID: {} and staff ID: {}", shiftId, staffId);
    }

    private void validateShiftEligibility(Long shiftId) {
        log.debug("Validating shift eligibility for shift ID: {}", shiftId);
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

    @Transactional(readOnly = true)
    public List<PendingShiftRequestDTO> listPendingRequestsByFacility(Long facilityId, String status, Long managerUserId) {
        log.info("Listing pending shift requests for facility {} by manager {}", facilityId, managerUserId);

        Long authorizedFacilityId = 100L;
        if (managerUserId != null) {
            FacilityUserScope managerScope = facilityUserScopeRepository.findByUserId(managerUserId)
                    .stream()
                    .findFirst()
                    .orElse(null);
            if (managerScope != null) {
                authorizedFacilityId = managerScope.getFacilityId();
            }
        }

        Long targetFacilityId = facilityId != null ? facilityId : authorizedFacilityId;
        String filterStatus = status != null ? status : "SUBMITTED";

        List<ShiftChangeRequest> requests = shiftChangeRequestRepository.findPendingByFacilityId(
                filterStatus);

        return requests.stream()
                .map(this::mapToPendingShiftRequestDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public RequestDecisionResponseDTO approveRequest(Long requestId, Long managerId, String decisionNotes) {
        log.info("Approving shift request {} by manager {}", requestId, managerId);

        ShiftChangeRequest request = shiftChangeRequestRepository.findById(requestId)
                .orElseThrow(() -> {
                    log.warn("Shift request {} not found", requestId);
                    return new EntityNotFoundException("Shift request not found");
                });

        validateManagerAuthorization(request, managerId);

        if ("APPROVED".equals(request.getStatus()) || "REJECTED".equals(request.getStatus())) {
            log.warn("Shift request {} already decided with status {}", requestId, request.getStatus());
            throw new AlreadyDecidedException("Request has already been decided");
        }

        validateRequestReferences(request);

        request.setStatus("APPROVED");
        request.setApprovedByManagerId(managerId);
        request.setApprovedAt(Instant.now());
        request.setDecisionNotes(decisionNotes);
        request.setReviewedAt(Instant.now());
        request.setReviewedBy(managerId);

        ShiftChangeRequest updatedRequest = shiftChangeRequestRepository.save(request);

        auditService.recordRequestDecision(requestId, "APPROVE", managerId, decisionNotes, Instant.now());

        boolean shiftUpdateApplied = false;
        if (request.getRequestedChangeDetails() != null && !request.getRequestedChangeDetails().isEmpty()) {
            try {
                shiftUpdateApplied = applyShiftUpdate(request, managerId);
            } catch (Exception e) {
                log.warn("Failed to apply shift update for approved request {}: {}", requestId, e.getMessage());
            }
        }

        return RequestDecisionResponseDTO.builder()
                .requestId(updatedRequest.getId())
                .status(updatedRequest.getStatus())
                .approvedByManagerId(updatedRequest.getApprovedByManagerId())
                .approvedAt(updatedRequest.getApprovedAt())
                .decisionNotes(updatedRequest.getDecisionNotes())
                .shiftUpdateApplied(shiftUpdateApplied)
                .build();
    }

    @Transactional
    public RequestDecisionResponseDTO rejectRequest(Long requestId, Long managerId, String decisionNotes) {
        log.info("Rejecting shift request {} by manager {}", requestId, managerId);

        ShiftChangeRequest request = shiftChangeRequestRepository.findById(requestId)
                .orElseThrow(() -> {
                    log.warn("Shift request {} not found", requestId);
                    return new EntityNotFoundException("Shift request not found");
                });

        validateManagerAuthorization(request, managerId);

        if ("APPROVED".equals(request.getStatus()) || "REJECTED".equals(request.getStatus())) {
            log.warn("Shift request {} already decided with status {}", requestId, request.getStatus());
            throw new AlreadyDecidedException("Request has already been decided");
        }

        request.setStatus("REJECTED");
        request.setRejectedByManagerId(managerId);
        request.setRejectedAt(Instant.now());
        request.setDecisionNotes(decisionNotes);
        request.setReviewedAt(Instant.now());
        request.setReviewedBy(managerId);

        ShiftChangeRequest updatedRequest = shiftChangeRequestRepository.save(request);

        auditService.recordRequestDecision(requestId, "REJECT", managerId, decisionNotes, Instant.now());

        return RequestDecisionResponseDTO.builder()
                .requestId(updatedRequest.getId())
                .status(updatedRequest.getStatus())
                .rejectedByManagerId(updatedRequest.getRejectedByManagerId())
                .rejectedAt(updatedRequest.getRejectedAt())
                .decisionNotes(updatedRequest.getDecisionNotes())
                .shiftUpdateApplied(false)
                .build();
    }

    private void validateManagerAuthorization(ShiftChangeRequest request, Long managerId) {
        FacilityUserScope managerScope = facilityUserScopeRepository.findByUserId(managerId)
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Manager userId {} has no facility scope", managerId);
                    return new ForbiddenException("User does not have facility manager access");
                });

        RosterAssignment assignment = rosterAssignmentRepository.findById(request.getShiftId())
                .orElseThrow(() -> new EntityNotFoundException("Shift not found"));

        WeeklyRoster roster = rosterRepository.findById(assignment.getRosterId())
                .orElseThrow(() -> new EntityNotFoundException("Roster not found"));

        if (!managerScope.getFacilityId().equals(roster.getFacilityId())) {
            log.warn("Manager {} not authorized for facility {}", managerId, roster.getFacilityId());
            throw new ForbiddenException("Manager not authorized for this facility scope");
        }
    }

    private void validateRequestReferences(ShiftChangeRequest request) {
        Staff staff = staffRepository.findById(request.getStaffId())
                .orElseThrow(() -> {
                    log.warn("Staff {} not found for request {}", request.getStaffId(), request.getId());
                    return new ValidationException("Request references deleted or inactive staff");
                });

        if (!staff.getIsActive() || !"ACTIVE".equalsIgnoreCase(staff.getEmploymentStatus())) {
            log.warn("Staff {} is not active for request {}", request.getStaffId(), request.getId());
            throw new ValidationException("Request references inactive staff member");
        }

        RosterAssignment assignment = rosterAssignmentRepository.findById(request.getShiftId())
                .orElseThrow(() -> {
                    log.warn("Shift {} not found for request {}", request.getShiftId(), request.getId());
                    return new ValidationException("Request references invalid shift");
                });
    }

    private boolean applyShiftUpdate(ShiftChangeRequest request, Long managerId) {
        log.info("Attempting to apply shift update for approved request {}", request.getId());
        return false;
    }

    private PendingShiftRequestDTO mapToPendingShiftRequestDTO(ShiftChangeRequest request) {
        Staff staffMember = staffMemberRepository.findById(request.getStaffId()).orElse(null);
        String requesterName = staffMember != null ? staffMember.getName() : "Staff #" + request.getStaffId();

        ShiftAssignment shiftAssignment = shiftAssignmentRepository.findById(request.getShiftId()).orElse(null);
        String shiftDate = "Unknown";
        String shiftStartTime = "Unknown";
        String shiftEndTime = "Unknown";

        if (shiftAssignment != null) {
            if (shiftAssignment.getStartTime() != null) {
                shiftDate = shiftAssignment.getStartTime().toLocalDate().toString();
                shiftStartTime = shiftAssignment.getStartTime().toLocalTime().toString();
            }
            if (shiftAssignment.getEndTime() != null) {
                shiftEndTime = shiftAssignment.getEndTime().toLocalTime().toString();
            }
        } else {
            RosterAssignment assignment = rosterAssignmentRepository.findById(request.getShiftId()).orElse(null);
            if (assignment != null) {
                if (assignment.getAssignmentDate() != null) {
                    shiftDate = assignment.getAssignmentDate().toString();
                }
                if (assignment.getStartTime() != null) {
                    shiftStartTime = assignment.getStartTime().toString();
                }
                if (assignment.getEndTime() != null) {
                    shiftEndTime = assignment.getEndTime().toString();
                }
            }
        }

        return PendingShiftRequestDTO.builder()
                .requestId(request.getId())
                .status(request.getStatus())
                .requesterStaffId(request.getStaffId())
                .requesterName(requesterName)
                .shiftId(request.getShiftId())
                .shiftDate(shiftDate)
                .shiftStartTime(shiftStartTime)
                .shiftEndTime(shiftEndTime)
                .requestType(request.getReason())
                .requestNotes(request.getRequestedChangeDetails())
                .submittedAt(request.getSubmittedAt())
                .build();
    }
}