package com.vis.service;

import com.vis.exception.ForbiddenException;
import com.vis.exception.UnsupportedRoleException;
import com.vis.model.RoleMapping;
import com.vis.repository.RoleMappingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorizationService {

    private static final Set<String> SUPPORTED_ROLES = Set.of("FACILITY_MANAGER", "GROUND_STAFF");

    public static boolean isSupportedRole(String role) {
        return SUPPORTED_ROLES.contains(role);
    }

    public static Set<String> getSupportedRoles() {
        return SUPPORTED_ROLES;
    }
    
    private static final Set<String> FACILITY_MANAGER_ENDPOINTS = Set.of(
        "/api/v1/staff/",
        "/api/v1/shifts/",
        "/api/v1/rosters/",
        "/api/v1/compliance/",
        "/api/v1/reference-data/",
        "/api/v1/export/",
        "/api/v1/audit/"
    );

    private final RoleMappingRepository roleMappingRepository;

    @Transactional(readOnly = true)
    public RoleMapping resolveAndValidateRole(Long userId, String correlationId) {
        RoleMapping roleMapping = roleMappingRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.error("Role mapping not found for user {} [correlationId: {}]", 
                            userId, correlationId);
                    return new UnsupportedRoleException("User role configuration not found");
                });

        if (!SUPPORTED_ROLES.contains(roleMapping.getRole())) {
            log.error("Unsupported role {} for user {} [correlationId: {}]", 
                    roleMapping.getRole(), userId, correlationId);
            throw new UnsupportedRoleException("User role is not supported: " + roleMapping.getRole());
        }

        log.debug("Role {} validated for user {} [correlationId: {}]", 
                roleMapping.getRole(), userId, correlationId);

        return roleMapping;
    }

    @Transactional(readOnly = true)
    public void validateRoleForEndpoint(String role, String endpointPath, String correlationId) {
        if (role == null || endpointPath == null) {
            log.warn("Invalid role or endpoint path [correlationId: {}]", correlationId);
            throw new ForbiddenException("Access denied");
        }

        boolean isFacilityManagerEndpoint = FACILITY_MANAGER_ENDPOINTS.stream()
                .anyMatch(endpointPath::startsWith);

        if (isFacilityManagerEndpoint && !"FACILITY_MANAGER".equals(role)) {
            log.warn("User with role {} attempted to access FACILITY_MANAGER endpoint {} [correlationId: {}]", 
                    role, endpointPath, correlationId);
            throw new ForbiddenException("Access denied: insufficient permissions");
        }

        log.debug("Role {} authorized for endpoint {} [correlationId: {}]", 
                role, endpointPath, correlationId);
    }
}