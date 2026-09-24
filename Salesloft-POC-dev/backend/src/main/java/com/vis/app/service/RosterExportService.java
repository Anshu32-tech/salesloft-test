package com.vis.app.service;

import com.vis.app.exception.CsvGenerationException;
import com.vis.app.exception.RosterNotFinalizedException;
import com.vis.app.exception.UnauthorizedExportException;
import com.vis.model.RosterAssignment;
import com.vis.model.Staff;
import com.vis.model.WeeklyRoster;
import com.vis.repository.RosterAssignmentRepository;
import com.vis.repository.StaffRepository;
import com.vis.repository.WeeklyRosterRepository;
import com.vis.util.SecurityContextHelper;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Exports a published roster as CSV.
 *
 * <p>Reads the live roster tables (weekly_rosters / roster_assignments / staff_members) that
 * the rest of the application writes to. The parallel com.vis.app.model entities this
 * previously used map to a different, unmaintained set of tables, so every export failed.
 */
@Service
public class RosterExportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final WeeklyRosterRepository rosterRepository;
    private final RosterAssignmentRepository assignmentRepository;
    private final StaffRepository staffRepository;
    private final SecurityContextHelper securityContextHelper;
    private final AuditService auditService;

    @Autowired
    public RosterExportService(WeeklyRosterRepository rosterRepository,
                               RosterAssignmentRepository assignmentRepository,
                               StaffRepository staffRepository,
                               SecurityContextHelper securityContextHelper,
                               AuditService auditService) {
        this.rosterRepository = rosterRepository;
        this.assignmentRepository = assignmentRepository;
        this.staffRepository = staffRepository;
        this.securityContextHelper = securityContextHelper;
        this.auditService = auditService;
    }

    // Not read-only: the roster itself is only read, but every export records an audit event.
    @Transactional
    public byte[] exportRosterToCsv(Long rosterId, String actorId) {
        WeeklyRoster roster = rosterRepository.findById(rosterId)
                .orElseThrow(() -> new EntityNotFoundException("Roster not found with id: " + rosterId));

        validateRosterStatus(roster);
        validateUserAuthorization(roster);

        List<RosterAssignment> assignments = assignmentRepository.findByRosterId(rosterId);

        try {
            byte[] csvData = generateCsvData(roster, assignments);

            auditService.recordExportEvent(
                    rosterId,
                    "CSV",
                    LocalDateTime.now(),
                    (long) csvData.length,
                    assignments.size(),
                    actorId,
                    null
            );

            return csvData;

        } catch (IOException e) {
            auditService.recordExportEvent(
                    rosterId,
                    "CSV",
                    LocalDateTime.now(),
                    0L,
                    0,
                    actorId,
                    e.getMessage()
            );
            throw new CsvGenerationException("Failed to generate CSV file: " + e.getMessage(), e);
        }
    }

    private void validateRosterStatus(WeeklyRoster roster) {
        String status = roster.getStatus();
        if (!"PUBLISHED".equalsIgnoreCase(status) && !"FINALIZED".equalsIgnoreCase(status)) {
            throw new RosterNotFinalizedException(
                    "Roster is not finalized — export blocked for draft rosters. Current status: " + status);
        }
    }

    private void validateUserAuthorization(WeeklyRoster roster) {
        if (roster.getFacilityId() == null) {
            throw new UnauthorizedExportException("Roster facility ID not set");
        }

        Long userFacilityId = securityContextHelper.getCurrentUserFacilityId();
        if (userFacilityId == null) {
            throw new UnauthorizedExportException("User facility scope not found");
        }

        if (!userFacilityId.equals(roster.getFacilityId())) {
            throw new UnauthorizedExportException("User does not have access to this roster's facility");
        }
    }

    private byte[] generateCsvData(WeeklyRoster roster, List<RosterAssignment> assignments) throws IOException {
        Map<Long, Staff> staffById = assignments.isEmpty()
                ? Collections.emptyMap()
                : staffRepository.findAllById(
                        assignments.stream()
                                .map(RosterAssignment::getStaffId)
                                .filter(java.util.Objects::nonNull)
                                .collect(Collectors.toSet()))
                    .stream()
                    .collect(Collectors.toMap(Staff::getId, Function.identity()));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);

        CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                .setHeader(
                        "Roster ID",
                        "Roster Week",
                        "Roster Status",
                        "Assignment ID",
                        "Shift Date",
                        "Shift Start Time",
                        "Shift End Time",
                        "Shift Type",
                        "Staff ID",
                        "Staff Name",
                        "Staff Role"
                )
                .build();

        try (CSVPrinter csvPrinter = new CSVPrinter(writer, csvFormat)) {
            for (RosterAssignment assignment : assignments) {
                Staff staff = assignment.getStaffId() != null ? staffById.get(assignment.getStaffId()) : null;

                csvPrinter.printRecord(
                        roster.getRosterId(),
                        roster.getWeekStartDate() != null ? roster.getWeekStartDate().format(DATE_FORMATTER) : "",
                        roster.getStatus(),
                        assignment.getAssignmentId(),
                        assignment.getAssignmentDate() != null ? assignment.getAssignmentDate().format(DATE_FORMATTER) : "",
                        assignment.getStartTime() != null ? assignment.getStartTime().format(TIME_FORMATTER) : "",
                        assignment.getEndTime() != null ? assignment.getEndTime().format(TIME_FORMATTER) : "",
                        assignment.getShiftType() != null ? assignment.getShiftType() : "",
                        assignment.getStaffId() != null ? assignment.getStaffId() : "",
                        staff != null ? staff.getName() : "",
                        staff != null ? staff.getRole() : ""
                );
            }

            csvPrinter.flush();
        }

        // Closing the printer above already flushed and closed the writer; flushing it again
        // throws "Stream closed". Closing a ByteArrayOutputStream is a no-op, so the bytes
        // are still available here.
        return outputStream.toByteArray();
    }
}
