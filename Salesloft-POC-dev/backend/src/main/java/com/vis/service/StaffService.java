package com.vis.service;

import com.vis.dto.StaffCreateRequest;
import com.vis.dto.StaffDeactivateResponse;
import com.vis.dto.StaffListResponse;
import com.vis.dto.StaffQueryParams;
import com.vis.dto.StaffResponse;
import com.vis.dto.StaffUpdateRequest;
import com.vis.exception.ConflictException;
import com.vis.exception.EntityNotFoundException;
import com.vis.exception.ForbiddenException;
import com.vis.exception.InvalidStateException;
import com.vis.model.AuditEvent;
import com.vis.model.FacilityUserScope;
import com.vis.model.Staff;
import com.vis.repository.AuditEventRepository;
import com.vis.repository.FacilityUserScopeRepository;
import com.vis.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StaffService {

    private final StaffRepository staffRepository;
    private final FacilityUserScopeRepository facilityUserScopeRepository;
    private final AuditEventRepository auditEventRepository;

    @Transactional
    public StaffResponse createStaff(StaffCreateRequest request, Long managerUserId) {
        log.info("Creating staff member for manager userId: {}", managerUserId);

        FacilityUserScope managerScope = facilityUserScopeRepository.findByUserId(managerUserId)
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Manager userId {} has no facility scope", managerUserId);
                    return new ForbiddenException("User does not have facility manager access");
                });

        Long facilityId = managerScope.getFacilityId();

        Staff staff = new Staff();
        staff.setName(request.getName());
        staff.setContact(request.getContact());
        staff.setRole(request.getRole());
        staff.setEmploymentStatus(request.getEmploymentStatus());
        staff.setFacilityId(facilityId);
        staff.setIsActive(true);

        Staff savedStaff = staffRepository.save(staff);
        log.info("Staff member created with id: {} for facility: {}", savedStaff.getId(), facilityId);

        AuditEvent auditEvent = new AuditEvent();
        auditEvent.setEntityType("STAFF_MEMBER");
        auditEvent.setEntityId(savedStaff.getId());
        auditEvent.setActor("MANAGER");
        auditEvent.setActionType("CREATE");
        auditEvent.setActorUserId(managerUserId);
        auditEvent.setFacilityContext(facilityId);
        auditEvent.setChanges(String.format(
                "{\"name\":\"%s\",\"contact\":\"%s\",\"role\":\"%s\",\"employmentStatus\":\"%s\"}",
                savedStaff.getName(),
                savedStaff.getContact(),
                savedStaff.getRole(),
                savedStaff.getEmploymentStatus()
        ));

        auditEventRepository.save(auditEvent);
        log.info("Audit event created for staff member id: {}", savedStaff.getId());

        return mapToStaffResponse(savedStaff);
    }

    @Transactional(readOnly = true)
    public StaffListResponse listStaff(Long managerUserId, StaffQueryParams queryParams) {
        log.info("Listing staff for manager userId: {}", managerUserId);

        FacilityUserScope managerScope = facilityUserScopeRepository.findByUserId(managerUserId)
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Manager userId {} has no facility scope", managerUserId);
                    return new ForbiddenException("User does not have facility manager access");
                });

        Long facilityId = managerScope.getFacilityId();

        List<Staff> staffList = staffRepository.findByFacilityIdAndIsActive(facilityId, true);

        if (queryParams != null && queryParams.getStatus() != null && !queryParams.getStatus().trim().isEmpty()) {
            String targetStatus = queryParams.getStatus().trim();
            staffList = staffList.stream()
                    .filter(s -> targetStatus.equalsIgnoreCase(s.getEmploymentStatus()))
                    .collect(Collectors.toList());
        }

        if (queryParams != null && queryParams.getSearch() != null && !queryParams.getSearch().trim().isEmpty()) {
            String searchTerm = queryParams.getSearch().trim().toLowerCase();
            staffList = staffList.stream()
                    .filter(s -> (s.getName() != null && s.getName().toLowerCase().contains(searchTerm)) ||
                                 (s.getContact() != null && s.getContact().toLowerCase().contains(searchTerm)))
                    .collect(Collectors.toList());
        }

        List<StaffResponse> staffResponses = staffList.stream()
                .map(this::mapToStaffResponse)
                .collect(Collectors.toList());

        log.info("Retrieved {} staff members for facility: {}", staffResponses.size(), facilityId);

        return StaffListResponse.builder()
                .staff(staffResponses)
                .totalCount(staffResponses.size())
                .build();
    }

    @Transactional
    public StaffResponse updateStaff(Long staffId, Long managerUserId, StaffUpdateRequest request) {
        log.info("Updating staff member id: {} for manager userId: {}", staffId, managerUserId);

        FacilityUserScope managerScope = facilityUserScopeRepository.findByUserId(managerUserId)
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Manager userId {} has no facility scope", managerUserId);
                    return new ForbiddenException("User does not have facility manager access");
                });

        Long facilityId = managerScope.getFacilityId();

        Staff existingStaff = staffRepository.findByFacilityIdAndId(facilityId, staffId)
                .orElseThrow(() -> {
                    log.warn("Staff member id: {} not found in facility: {}", staffId, facilityId);
                    return new EntityNotFoundException("Staff member not found");
                });

        if (!existingStaff.getIsActive()) {
            log.warn("Attempt to update inactive staff member id: {}", staffId);
            throw new EntityNotFoundException("Staff member not found");
        }

        String beforeState = String.format(
                "{\"name\":\"%s\",\"contact\":\"%s\",\"role\":\"%s\",\"employmentStatus\":\"%s\"}",
                existingStaff.getName(),
                existingStaff.getContact(),
                existingStaff.getRole(),
                existingStaff.getEmploymentStatus()
        );

        existingStaff.setName(request.getName());
        existingStaff.setContact(request.getContact());
        existingStaff.setRole(request.getRole());
        existingStaff.setEmploymentStatus(request.getEmploymentStatus());

        Staff updatedStaff;
        try {
            updatedStaff = staffRepository.save(existingStaff);
        } catch (ObjectOptimisticLockingFailureException e) {
            log.warn("Optimistic locking failure for staff id: {}", staffId);
            throw new ConflictException("Staff member was modified by another user. Please refresh and try again.");
        }

        log.info("Staff member id: {} updated successfully", staffId);

        String afterState = String.format(
                "{\"name\":\"%s\",\"contact\":\"%s\",\"role\":\"%s\",\"employmentStatus\":\"%s\"}",
                updatedStaff.getName(),
                updatedStaff.getContact(),
                updatedStaff.getRole(),
                updatedStaff.getEmploymentStatus()
        );

        AuditEvent auditEvent = new AuditEvent();
        auditEvent.setEntityType("STAFF_MEMBER");
        auditEvent.setEntityId(updatedStaff.getId());
        auditEvent.setActor("MANAGER");
        auditEvent.setActionType("UPDATE");
        auditEvent.setActorUserId(managerUserId);
        auditEvent.setFacilityContext(facilityId);
        auditEvent.setChanges(String.format("{\"before\":%s,\"after\":%s}", beforeState, afterState));

        auditEventRepository.save(auditEvent);
        log.info("Audit event created for staff member update id: {}", updatedStaff.getId());

        return mapToStaffResponse(updatedStaff);
    }

    @Transactional
    public StaffDeactivateResponse deactivateStaff(Long staffId, Long managerUserId) {
        log.info("Deactivating staff member id: {} for manager userId: {}", staffId, managerUserId);

        FacilityUserScope managerScope = facilityUserScopeRepository.findByUserId(managerUserId)
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Manager userId {} has no facility scope", managerUserId);
                    return new ForbiddenException("User does not have facility manager access");
                });

        Long facilityId = managerScope.getFacilityId();

        Staff existingStaff = staffRepository.findByFacilityIdAndId(facilityId, staffId)
                .orElseThrow(() -> {
                    log.warn("Staff member id: {} not found in facility: {}", staffId, facilityId);
                    return new EntityNotFoundException("Staff member not found");
                });

        if (!existingStaff.getIsActive()) {
            log.warn("Staff member id: {} is already inactive", staffId);
            throw new EntityNotFoundException("Staff member not found");
        }

        existingStaff.setIsActive(false);

        Staff deactivatedStaff;
        try {
            deactivatedStaff = staffRepository.save(existingStaff);
        } catch (ObjectOptimisticLockingFailureException e) {
            log.warn("Optimistic locking failure for staff id: {}", staffId);
            throw new ConflictException("Staff member was modified by another user. Please refresh and try again.");
        }

        Instant deactivatedAt = Instant.now();
        log.info("Staff member id: {} deactivated successfully at {}", staffId, deactivatedAt);

        AuditEvent auditEvent = new AuditEvent();
        auditEvent.setEntityType("STAFF_MEMBER");
        auditEvent.setEntityId(deactivatedStaff.getId());
        auditEvent.setActor("MANAGER");
        auditEvent.setActionType("DEACTIVATE");
        auditEvent.setActorUserId(managerUserId);
        auditEvent.setFacilityContext(facilityId);
        auditEvent.setChanges(String.format(
                "{\"isActive\":false,\"deactivatedAt\":\"%s\"}",
                deactivatedAt
        ));

        auditEventRepository.save(auditEvent);
        log.info("Audit event created for staff member deactivation id: {}", deactivatedStaff.getId());

        return StaffDeactivateResponse.builder()
                .message("Staff member deactivated successfully. Historical roster data has been retained.")
                .staffId(deactivatedStaff.getId())
                .deactivatedAt(deactivatedAt)
                .historicalDataRetained(true)
                .build();
    }

    @Transactional(readOnly = true)
    public StaffResponse getStaffById(Long staffId, Long managerUserId) {
        log.info("Retrieving staff member id: {} for manager userId: {}", staffId, managerUserId);

        FacilityUserScope managerScope = facilityUserScopeRepository.findByUserId(managerUserId)
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Manager userId {} has no facility scope", managerUserId);
                    return new ForbiddenException("User does not have facility manager access");
                });

        Long facilityId = managerScope.getFacilityId();

        Staff staff = staffRepository.findByFacilityIdAndId(facilityId, staffId)
                .orElseThrow(() -> {
                    log.warn("Staff member id: {} not found in facility: {}", staffId, facilityId);
                    return new EntityNotFoundException("Staff member not found");
                });

        if (!staff.getIsActive()) {
            log.warn("Attempt to retrieve inactive staff member id: {}", staffId);
            throw new EntityNotFoundException("Staff member not found");
        }

        log.info("Staff member id: {} retrieved successfully", staffId);
        return mapToStaffResponse(staff);
    }

    private StaffResponse mapToStaffResponse(Staff staff) {
        return StaffResponse.builder()
                .id(staff.getId())
                .name(staff.getName())
                .contact(staff.getContact())
                .role(staff.getRole())
                .employmentStatus(staff.getEmploymentStatus())
                .facilityId(staff.getFacilityId())
                .createdAt(staff.getCreatedAt())
                .updatedAt(staff.getUpdatedAt())
                .schedulingEligible(isSchedulingEligible(staff))
                .build();
    }

    private Boolean isSchedulingEligible(Staff staff) {
        if (staff == null) return false;
        boolean activeFlag = staff.getIsActive() == null || staff.getIsActive();
        return activeFlag && "ACTIVE".equalsIgnoreCase(staff.getEmploymentStatus());
    }
}