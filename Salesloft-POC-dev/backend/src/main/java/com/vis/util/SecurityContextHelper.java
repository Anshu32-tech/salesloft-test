package com.vis.util;

import com.vis.model.FacilityUserScope;
import com.vis.model.User;
import com.vis.repository.FacilityUserScopeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("utilSecurityContextHelper")
@RequiredArgsConstructor
public class SecurityContextHelper {

    private final FacilityUserScopeRepository facilityUserScopeRepository;

    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new com.vis.exception.UnauthorizedException("User is not authenticated");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof User user) {
            return user.getId();
        }
        throw new com.vis.exception.UnauthorizedException("Invalid authentication principal");
    }

    public void validateManagerRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new com.vis.exception.UnauthorizedException("User is not authenticated");
        }
        boolean hasManagerRole = authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_FACILITY_MANAGER"));
        if (!hasManagerRole) {
            throw new com.vis.exception.ForbiddenException("User does not have manager role");
        }
    }

    public void validateFacilityAccess(Long facilityId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new com.vis.exception.UnauthorizedException("User is not authenticated");
        }
        if (facilityId == null) {
            throw new com.vis.exception.ForbiddenException("Facility ID is required for facility access validation");
        }
        Long userId = getCurrentUserId();
        Long userFacilityId = getFacilityIdForUser(userId);
        if (!facilityId.equals(userFacilityId)) {
            throw new com.vis.exception.ForbiddenException(
                    "User does not have access to facility " + facilityId);
        }
    }

    /**
     * Resolve the facility a given user belongs to via their facility scope record.
     * Shared by validateFacilityAccess and any caller needing a consistent source
     * of truth for "what facility does this user belong to".
     */
    public Long getFacilityIdForUser(Long userId) {
        FacilityUserScope scope = facilityUserScopeRepository.findByUserId(userId)
                .orElseThrow(() -> new com.vis.exception.ForbiddenException(
                        "User has no facility scope assigned"));
        return scope.getFacilityId();
    }

    /**
     * Resolve the facility ID for the currently authenticated user.
     */
    public Long getCurrentUserFacilityId() {
        return getFacilityIdForUser(getCurrentUserId());
    }
}
