package com.vis.controller;

import com.vis.dto.AuditEntryDTO;
import com.vis.exception.FilterOutOfRangeException;
import com.vis.exception.InvalidFilterException;
import com.vis.service.AuditService;
import com.vis.util.SecurityContextHelper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * REST controller for audit history retrieval.
 * Exposes GET /api/audit/entries endpoint with filtering and pagination.
 * Facility Manager role required for access.
 */
@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService auditService;
    private final SecurityContextHelper securityContextHelper;

    public AuditController(AuditService auditService, SecurityContextHelper securityContextHelper) {
        this.auditService = auditService;
        this.securityContextHelper = securityContextHelper;
    }

    /**
     * Retrieve audit entries with optional filtering.
     * Facility scoping is mandatory - managers view only permitted audit records within their facility scope.
     *
     * @param entityType optional filter by entity type
     * @param entityId optional filter by entity ID
     * @param startDate optional filter by start date (ISO 8601)
     * @param endDate optional filter by end date (ISO 8601)
     * @param actorId optional filter by actor ID
     * @param action optional filter by action type
     * @param page page number (default 0)
     * @param size page size (default 20)
     * @param authentication current authenticated user
     * @return paginated audit entries
     */
    @GetMapping("/entries")
    @PreAuthorize("hasRole('FACILITY_MANAGER')")
    public ResponseEntity<Page<AuditEntryDTO>> getAuditEntries(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String entityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(required = false) String actorId,
            @RequestParam(required = false) String action,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        // Validate filter parameters syntactically
        validateFilterParameters(startDate, endDate, page, size);

        // Extract facility ID from authenticated user context
        Long facilityId = extractFacilityId(authentication);
        Long parsedEntityId = parseEntityId(entityId);

        // Create pageable
        Pageable pageable = PageRequest.of(page, size);

        // Retrieve audit entries with facility scoping
        Page<AuditEntryDTO> auditEntries = auditService.retrieveAuditEntries(
                entityType, parsedEntityId, startDate, endDate, actorId, action, facilityId, pageable);

        return ResponseEntity.ok(auditEntries);
    }

    /**
     * Validate filter parameters syntactically.
     * Throws InvalidFilterException for invalid parameters.
     * Throws FilterOutOfRangeException for out-of-range values.
     */
    private void validateFilterParameters(Instant startDate, Instant endDate, int page, int size) {
        // Validate date range
        if (startDate != null && endDate != null) {
            if (endDate.isBefore(startDate)) {
                throw new InvalidFilterException("End date must be after start date");
            }
            // Check if date range is too large (e.g., more than 1 year)
            long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
            if (daysBetween > 365) {
                throw new FilterOutOfRangeException("Date range cannot exceed 365 days");
            }
        }

        // Validate pagination parameters
        if (page < 0) {
            throw new InvalidFilterException("Page number must be non-negative");
        }
        if (size <= 0 || size > 100) {
            throw new FilterOutOfRangeException("Page size must be between 1 and 100");
        }
    }

    /**
     * Extract facility ID from authenticated user context.
     * Delegates to SecurityContextHelper, which resolves the facility via the
     * user's FacilityUserScope record - the same source of truth used for
     * facility-scoping checks elsewhere (e.g. roster generation).
     */
    private Long extractFacilityId(Authentication authentication) {
        return securityContextHelper.getCurrentUserFacilityId();
    }

    private Long parseEntityId(String entityId) {
        if (entityId == null || entityId.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(entityId.trim());
        } catch (NumberFormatException ex) {
            throw new InvalidFilterException("entityId must be a valid numeric value", ex);
        }
    }
}
