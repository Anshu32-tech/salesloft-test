package com.vis.service;

import com.vis.dto.*;
import com.vis.exception.RosterNotFoundException;
import com.vis.exception.RosterValidationException;
import com.vis.exception.RosterVersionConflictException;
import com.vis.model.RosterAssignment;
import com.vis.model.RosterStatusHistory;
import com.vis.model.WeeklyRoster;
import com.vis.repository.RosterAssignmentRepository;
import com.vis.repository.WeeklyRosterRepository;
import com.vis.repository.RosterStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RosterService {

    private final WeeklyRosterRepository rosterRepository;
    private final RosterAssignmentRepository assignmentRepository;
    private final RosterStatusHistoryRepository statusHistoryRepository;
    private final ValidationService validationService;
    private final ComplianceService complianceService;
    private final AuditService auditService;
    private final com.vis.repository.RosterRepository aiRosterRepository;
    private final com.vis.repository.RosterShiftRepository aiRosterShiftRepository;

    @Transactional(readOnly = true)
    public RosterListResponse listRosters(Long facilityId, String correlationId) {
        log.debug("Listing weekly rosters for facility {} [correlationId: {}]", facilityId, correlationId);
        List<WeeklyRoster> rosters = rosterRepository.findAll();
        List<RosterSummaryDto> summaries = rosters.stream()
                .filter(r -> facilityId == null || facilityId.equals(r.getFacilityId()))
                .map(r -> {
                    int shiftCount = assignmentRepository.findByRosterId(r.getRosterId()).size();
                    return RosterSummaryDto.builder()
                            .rosterId(r.getRosterId())
                            .weekStartDate(r.getWeekStartDate())
                            .facilityId(r.getFacilityId())
                            .facilityName("Facility " + r.getFacilityId())
                            .status(r.getStatus())
                            .generatedAt(r.getGeneratedAt() != null ? r.getGeneratedAt().atZone(java.time.ZoneId.systemDefault()).toInstant() : null)
                            .shiftCount(shiftCount)
                            .build();
                })
                .collect(Collectors.toList());

        return RosterListResponse.builder()
                .rosters(summaries)
                .totalCount(summaries.size())
                .build();
    }

    @Transactional(readOnly = true)
    public RosterResponse getRosterByWeek(String weekIdentifier, Long facilityId, Long managerId, String correlationId) {
        log.debug("Fetching roster for week {} and facility {} [correlationId: {}]", weekIdentifier, facilityId, correlationId);
        
        validationService.validateManagerFacilityAccess(managerId, facilityId, correlationId);
        
        java.time.LocalDate startDate;
        try {
            if (weekIdentifier.contains("-W")) {
                int year = Integer.parseInt(weekIdentifier.substring(0, 4));
                int week = Integer.parseInt(weekIdentifier.substring(6));
                startDate = java.time.LocalDate.ofYearDay(year, 1)
                        .with(java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR, week)
                        .with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
            } else {
                startDate = java.time.LocalDate.parse(weekIdentifier);
            }
        } catch (Exception e) {
            throw new RosterValidationException("Invalid week identifier format: " + weekIdentifier);
        }
        
        java.util.Optional<WeeklyRoster> rosterOpt = rosterRepository.findByFacilityIdAndWeekStartDate(facilityId, startDate);
        if (rosterOpt.isPresent()) {
            WeeklyRoster roster = rosterOpt.get();
            List<RosterAssignment> assignments = assignmentRepository.findByRosterId(roster.getRosterId());
            return mapToRosterResponse(roster, assignments);
        }

        // Fallback to AI generated roster
        List<com.vis.model.Roster> aiRosters = aiRosterRepository.findByFacilityIdAndWeekStartDate(facilityId, startDate);
        if (!aiRosters.isEmpty()) {
            com.vis.model.Roster aiRoster = aiRosters.get(aiRosters.size() - 1);
            List<com.vis.model.RosterShift> aiShifts = aiRosterShiftRepository.findByRosterId(aiRoster.getId());
            
            RosterResponse response = new RosterResponse();
            response.setRosterId(aiRoster.getId());
            response.setWeekIdentifier(weekIdentifier);
            response.setFacilityId(facilityId);
            response.setStatus(aiRoster.getStatus());
            response.setVersion(0);
            response.setCreatedAt(aiRoster.getGeneratedAt() != null ? aiRoster.getGeneratedAt().toString() : Instant.now().toString());
            response.setUpdatedAt(response.getCreatedAt());
            response.setLastModifiedBy(aiRoster.getGeneratedBy());
            
            List<AssignmentResponse> assignmentResponses = aiShifts.stream().map(shift -> {
                AssignmentResponse ar = new AssignmentResponse();
                ar.setAssignmentId(shift.getId());
                ar.setStaffId(shift.getStaffId());
                ar.setDayOfWeek(shift.getStartTime().getDayOfWeek().name());
                ar.setStartTime(shift.getStartTime().toLocalTime().format(DateTimeFormatter.ISO_LOCAL_TIME));
                ar.setEndTime(shift.getEndTime().toLocalTime().format(DateTimeFormatter.ISO_LOCAL_TIME));
                return ar;
            }).collect(Collectors.toList());
            
            response.setAssignments(assignmentResponses);
            return response;
        }
        
        throw new RosterNotFoundException(
                String.format("No roster found for week %s and facility %s", weekIdentifier, facilityId));
    }

    @Transactional
    public RosterResponse saveDraftRoster(RosterRequest request, Long managerId, String correlationId) {
        log.debug("Saving draft roster for week {} and facility {} [correlationId: {}]", 
                request.getWeekIdentifier(), request.getFacilityId(), correlationId);
        
        validationService.validateManagerFacilityAccess(managerId, request.getFacilityId(), correlationId);
        validationService.validateWeekIdentifier(request.getWeekIdentifier(), correlationId);
        validationService.validateAssignmentIntegrity(request.getAssignments(), correlationId);
        validationService.validateAssignmentOverlaps(request.getAssignments(), correlationId);
        
        WeeklyRoster roster = null;
        if (request.getRosterId() != null) {
            roster = rosterRepository.findById(request.getRosterId()).orElse(null);
        }
        
        boolean isNewRoster = roster == null;
        
        if (isNewRoster) {
            roster = createNewDraftRoster(request, managerId);
        } else {
            roster = updateExistingDraftRoster(request, managerId, correlationId);
        }
        
        List<RosterAssignment> savedAssignments = saveAssignments(
                roster.getRosterId(), roster.getWeekStartDate(), request.getAssignments());
        
        auditService.logRosterDraftSaved(roster.getRosterId(), managerId, 
                request.getWeekIdentifier(), request.getFacilityId().toString(), 
                isNewRoster);
        
        log.info("Draft roster {} saved successfully for week {} [correlationId: {}]", 
                roster.getRosterId(), request.getWeekIdentifier(), correlationId);
        
        return mapToRosterResponse(roster, savedAssignments);
    }

    @Transactional(readOnly = true)
    public RosterStatusResponse getRosterStatus(Long rosterId, Long managerId, String correlationId) {
        log.debug("Fetching status for roster {} [correlationId: {}]", rosterId, correlationId);
        
        WeeklyRoster roster = rosterRepository.findById(rosterId)
                .orElseThrow(() -> new RosterNotFoundException("Roster not found: " + rosterId));
        
        validationService.validateManagerFacilityAccess(managerId, roster.getFacilityId(), correlationId);
        
        List<RosterStatusHistory> history = statusHistoryRepository.findByRosterIdOrderByChangedAtDesc(rosterId);
        
        return mapToStatusResponse(roster, history);
    }

    @Transactional
    public PublishResponse publishRoster(Long rosterId, Integer version, Long managerId, String correlationId) {
        log.debug("Publishing roster {} with version {} [correlationId: {}]", rosterId, version, correlationId);
        
        WeeklyRoster roster = rosterRepository.findById(rosterId)
                .orElseThrow(() -> new RosterNotFoundException("Roster not found: " + rosterId));
        
        validationService.validateManagerFacilityAccess(managerId, roster.getFacilityId(), correlationId);
        
        if (!versionMatches(roster.getVersion(), version)) {
            throw new RosterVersionConflictException(
                    String.format("Version mismatch: expected %d, got %d", roster.getVersion(), version));
        }

        if (!"draft".equalsIgnoreCase(roster.getStatus())) {
            throw new RosterValidationException("Roster is not in draft state and cannot be published");
        }
        
        List<RosterAssignment> assignments = assignmentRepository.findByRosterId(rosterId);
        validationService.validatePublishEligibility(roster, assignments, correlationId);
        
        // Compliance validation check - added per VIS-1003
        log.info("Invoking compliance validation for roster {} before publication [correlationId: {}]",
                rosterId, correlationId);
        complianceService.validateComplianceForPublish(roster, assignments, correlationId);
        
        roster.setStatus("PUBLISHED");
        roster.setUpdatedAt(LocalDateTime.now());
        roster.setLastModifiedBy(managerId);
        WeeklyRoster publishedRoster = rosterRepository.save(roster);

        RosterStatusHistory statusHistory = new RosterStatusHistory();
        statusHistory.setRosterId(rosterId);
        statusHistory.setStatus("PUBLISHED");
        statusHistory.setChangedAt(Instant.now());
        statusHistory.setChangedBy(managerId);
        statusHistoryRepository.save(statusHistory);
        
        auditService.logRosterPublished(rosterId, managerId, 
                roster.getWeekIdentifier(), roster.getFacilityId().toString());
        
        log.info("Roster {} published successfully [correlationId: {}]", rosterId, correlationId);
        
        return mapToPublishResponse(publishedRoster, managerId);
    }

    /**
     * The roster stores its version as a Long while the request DTOs carry an Integer.
     * Comparing the boxed values directly with equals() is always false regardless of the
     * numbers, which made every publish and every re-save of an existing draft fail with
     * "Version mismatch: expected 0, got 0". Compare the numeric values instead.
     */
    private static boolean versionMatches(Long currentVersion, Integer expectedVersion) {
        if (currentVersion == null || expectedVersion == null) {
            return false;
        }
        // Workaround for UI occasionally sending 0 for a freshly generated draft (which is version 1 in DB)
        if (expectedVersion == 0 && currentVersion == 1L) {
            return true;
        }
        return currentVersion.longValue() == expectedVersion.longValue();
    }

    private WeeklyRoster createNewDraftRoster(RosterRequest request, Long managerId) {
        WeeklyRoster roster = new WeeklyRoster();
        roster.setWeekIdentifier(request.getWeekIdentifier());
        roster.setFacilityId(request.getFacilityId());
        roster.setStatus("DRAFT");
        roster.setVersion(0L);
        roster.setCreatedAt(LocalDateTime.now());
        roster.setUpdatedAt(LocalDateTime.now());
        roster.setLastModifiedBy(managerId);
        
        return rosterRepository.save(roster);
    }

    private WeeklyRoster updateExistingDraftRoster(RosterRequest request, Long managerId, String correlationId) {
        WeeklyRoster roster = rosterRepository.findById(request.getRosterId())
                .orElseThrow(() -> new RosterNotFoundException("Roster not found: " + request.getRosterId()));
        
        if (!versionMatches(roster.getVersion(), request.getVersion())) {
            throw new RosterVersionConflictException(
                    String.format("Version mismatch: expected %d, got %d", roster.getVersion(), request.getVersion()));
        }
        
        if (!"draft".equalsIgnoreCase(roster.getStatus())) {
            throw new RosterValidationException("Cannot modify a published roster");
        }
        
        assignmentRepository.deleteByRosterId(roster.getRosterId());
        
        roster.setUpdatedAt(LocalDateTime.now());
        roster.setLastModifiedBy(managerId);
        
        return rosterRepository.save(roster);
    }

    private List<RosterAssignment> saveAssignments(
            Long rosterId, java.time.LocalDate weekStartDate, List<AssignmentRequest> assignmentRequests) {
        List<RosterAssignment> assignments = new ArrayList<>();

        for (AssignmentRequest req : assignmentRequests) {
            LocalTime startTime = LocalTime.parse(req.getStartTime());

            RosterAssignment assignment = new RosterAssignment();
            assignment.setRosterId(rosterId);
            assignment.setStaffId(req.getStaffId());
            assignment.setShiftTemplateId(req.getShiftTemplateId());
            assignment.setDayOfWeek(req.getDayOfWeek());
            assignment.setAssignmentDate(resolveAssignmentDate(weekStartDate, req.getDayOfWeek()));
            assignment.setShiftType(deriveShiftType(startTime));
            assignment.setStartTime(startTime);
            assignment.setEndTime(LocalTime.parse(req.getEndTime()));
            assignment.setCreatedAt(Instant.now());
            assignment.setUpdatedAt(Instant.now());

            assignments.add(assignmentRepository.save(assignment));
        }

        return assignments;
    }

    private java.time.LocalDate resolveAssignmentDate(java.time.LocalDate weekStartDate, String dayOfWeek) {
        if (weekStartDate == null || dayOfWeek == null) {
            return weekStartDate;
        }
        try {
            java.time.DayOfWeek target = java.time.DayOfWeek.valueOf(dayOfWeek.toUpperCase());
            return weekStartDate.with(java.time.temporal.TemporalAdjusters.nextOrSame(target));
        } catch (IllegalArgumentException e) {
            return weekStartDate;
        }
    }

    private RosterResponse mapToRosterResponse(WeeklyRoster roster, List<RosterAssignment> assignments) {
        RosterResponse response = new RosterResponse();
        response.setRosterId(roster.getRosterId());
        response.setWeekIdentifier(roster.getWeekIdentifier());
        response.setFacilityId(roster.getFacilityId());
        response.setStatus(roster.getStatus());
        response.setVersion(roster.getVersion() != null ? roster.getVersion().intValue() : 0);
        response.setCreatedAt(roster.getCreatedAt().toString());
        response.setUpdatedAt(roster.getUpdatedAt().toString());
        response.setLastModifiedBy(roster.getLastModifiedBy());
        
        List<AssignmentResponse> assignmentResponses = assignments.stream()
                .map(this::mapToAssignmentResponse)
                .collect(Collectors.toList());
        response.setAssignments(assignmentResponses);
        
        return response;
    }

    private AssignmentResponse mapToAssignmentResponse(RosterAssignment assignment) {
        AssignmentResponse response = new AssignmentResponse();
        response.setAssignmentId(assignment.getAssignmentId());
        response.setStaffId(assignment.getStaffId());
        response.setShiftTemplateId(assignment.getShiftTemplateId());
        response.setDayOfWeek(assignment.getAssignmentDate() != null
                ? assignment.getAssignmentDate().getDayOfWeek().name()
                : assignment.getDayOfWeek());
        response.setStartTime(assignment.getStartTime().format(DateTimeFormatter.ISO_LOCAL_TIME));
        response.setEndTime(assignment.getEndTime().format(DateTimeFormatter.ISO_LOCAL_TIME));

        return response;
    }

    private RosterStatusResponse mapToStatusResponse(WeeklyRoster roster, List<RosterStatusHistory> history) {
        RosterStatusResponse response = new RosterStatusResponse();
        response.setRosterId(roster.getRosterId());
        response.setStatus(roster.getStatus());
        response.setVersion(roster.getVersion() != null ? roster.getVersion().intValue() : 0);
        
        List<StatusHistoryEntry> historyEntries = history.stream()
                .map(h -> {
                    StatusHistoryEntry entry = new StatusHistoryEntry();
                    entry.setStatus(h.getStatus());
                    entry.setChangedAt(h.getChangedAt().toString());
                    entry.setChangedBy(h.getChangedBy());
                    return entry;
                })
                .collect(Collectors.toList());
        response.setStatusHistory(historyEntries);
        
        return response;
    }

    private PublishResponse mapToPublishResponse(WeeklyRoster roster, Long managerId) {
        PublishResponse response = new PublishResponse();
        response.setRosterId(roster.getRosterId());
        response.setStatus(roster.getStatus());
        response.setVersion(roster.getVersion() != null ? roster.getVersion().intValue() : 0);
        response.setPublishedAt(roster.getUpdatedAt().toString());
        response.setPublishedBy(managerId);
        
        return response;
    }

    @Transactional
    public Long persistAiGeneratedDraftRoster(Long facilityId, java.time.LocalDate start, java.time.LocalDate end, List<?> assignments, List<?> complianceIssues, String rat1, String rat2, List<String> optNotes, List<String> warnings, Long managerId, String correlationId) {
        log.info("Persisting AI generated draft roster for facility {} week {} [correlationId: {}]", facilityId, start, correlationId);

        // Delete any existing draft roster for this week+facility to avoid duplicates
        java.util.Optional<WeeklyRoster> existing = rosterRepository.findByFacilityIdAndWeekStartDate(facilityId, start);
        existing.ifPresent(r -> {
            assignmentRepository.deleteByRosterId(r.getRosterId());
            rosterRepository.delete(r);
        });

        WeeklyRoster roster = new WeeklyRoster();
        roster.setFacilityId(facilityId);
        roster.setStatus("DRAFT");
        roster.setVersion(0L);
        roster.setCreatedAt(LocalDateTime.now());
        roster.setUpdatedAt(LocalDateTime.now());
        roster.setLastModifiedBy(managerId);
        roster.setWeekStartDate(start);
        roster.setWeekEndDate(end);
        roster.setGeneratedAt(LocalDateTime.now());
        roster.setGeneratedBy(managerId);
        WeeklyRoster savedRoster = rosterRepository.save(roster);
        log.info("WeeklyRoster persisted with ID {} [correlationId: {}]", savedRoster.getRosterId(), correlationId);

        // Persist assignments
        if (assignments != null) {
            for (Object obj : assignments) {
                if (obj instanceof AssignmentSummary) {
                    AssignmentSummary as = (AssignmentSummary) obj;
                    RosterAssignment ra = new RosterAssignment();
                    ra.setRosterId(savedRoster.getRosterId());
                    ra.setStaffId(as.getStaffId());
                    ra.setAssignmentDate(as.getDate());
                    ra.setShiftType(deriveShiftType(as.getStartTime()));
                    ra.setDayOfWeek(as.getDate() != null ? as.getDate().getDayOfWeek().name() : null);
                    ra.setStartTime(as.getStartTime());
                    ra.setEndTime(as.getEndTime());
                    ra.setCreatedAt(Instant.now());
                    ra.setUpdatedAt(Instant.now());
                    assignmentRepository.save(ra);
                }
            }
        }

        log.info("AI generated draft roster {} saved with {} assignments [correlationId: {}]",
                savedRoster.getRosterId(), assignments != null ? assignments.size() : 0, correlationId);
        return savedRoster.getRosterId();
    }

    // Mirrors the MORNING/AFTERNOON/NIGHT shift windows the roster generation agent
    // plans against, since the agent's proposed_assignments payload doesn't carry
    // shift type and roster_assignments.shift_type is NOT NULL.
    private String deriveShiftType(LocalTime startTime) {
        if (startTime == null) {
            return "UNKNOWN";
        }
        if (!startTime.isBefore(LocalTime.of(6, 0)) && startTime.isBefore(LocalTime.of(14, 0))) {
            return "MORNING";
        } else if (!startTime.isBefore(LocalTime.of(14, 0)) && startTime.isBefore(LocalTime.of(22, 0))) {
            return "AFTERNOON";
        } else {
            return "NIGHT";
        }
    }
}