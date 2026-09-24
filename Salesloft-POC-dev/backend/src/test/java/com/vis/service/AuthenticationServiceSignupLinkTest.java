package com.vis.service;

import com.vis.dto.SignupRequest;
import com.vis.exception.ConflictException;
import com.vis.exception.EntityNotFoundException;
import com.vis.model.FacilityUserScope;
import com.vis.model.RoleMapping;
import com.vis.model.Staff;
import com.vis.model.User;
import com.vis.repository.FacilityUserScopeRepository;
import com.vis.repository.RoleMappingRepository;
import com.vis.repository.StaffMemberRepository;
import com.vis.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthenticationServiceSignupLinkTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleMappingRepository roleMappingRepository;
    @Mock private FacilityUserScopeRepository facilityUserScopeRepository;
    @Mock private StaffMemberRepository staffMemberRepository;
    @Mock private AuthorizationService authorizationService;
    @Mock private PasswordEncoder passwordEncoder;

    private AuthenticationService authenticationService;

    private static final Long FACILITY_ID = 100L;
    private static final Long STAFF_ID = 55L;

    @BeforeEach
    void setUp() {
        authenticationService = new AuthenticationService(
                userRepository, roleMappingRepository, facilityUserScopeRepository,
                staffMemberRepository, authorizationService, passwordEncoder);

        ReflectionTestUtils.setField(authenticationService, "jwtSecret",
                "test-secret-key-that-is-long-enough-for-hmac-sha-256-algorithm");
        ReflectionTestUtils.setField(authenticationService, "jwtExpirationMinutes", 1440L);

        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(userRepository.findByStaffId(any())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(9L);
            return u;
        });
        when(roleMappingRepository.save(any(RoleMapping.class))).thenAnswer(inv -> inv.getArgument(0));
        when(facilityUserScopeRepository.save(any(FacilityUserScope.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private SignupRequest signupRequest(Long staffId) {
        return SignupRequest.builder()
                .username("newstaff")
                .password("Password123!")
                .role("GROUND_STAFF")
                .facilityId(FACILITY_ID)
                .facilityName("St. Jude General Hospital")
                .staffId(staffId)
                .build();
    }

    private Staff staffInFacility(Long facilityId) {
        Staff staff = new Staff();
        staff.setId(STAFF_ID);
        staff.setFacilityId(facilityId);
        staff.setName("New Hire");
        staff.setIsActive(true);
        staff.setEmploymentStatus("ACTIVE");
        return staff;
    }

    @Test
    void signup_withStaffId_persistsTheLinkOnTheAccount() {
        when(staffMemberRepository.findById(STAFF_ID)).thenReturn(Optional.of(staffInFacility(FACILITY_ID)));

        authenticationService.signup(signupRequest(STAFF_ID), "corr-1");

        ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedUser.capture());
        assertEquals(STAFF_ID, savedUser.getValue().getStaffId(),
                "the account must record which staff member it represents");
    }

    @Test
    void signup_withoutStaffId_leavesTheLinkUnset() {
        authenticationService.signup(signupRequest(null), "corr-2");

        ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedUser.capture());
        assertNull(savedUser.getValue().getStaffId());
        verify(staffMemberRepository, never()).findById(any());
    }

    @Test
    void signup_withUnknownStaffId_isRejected() {
        when(staffMemberRepository.findById(STAFF_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> authenticationService.signup(signupRequest(STAFF_ID), "corr-3"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void signup_withStaffFromAnotherFacility_isRejected() {
        when(staffMemberRepository.findById(STAFF_ID)).thenReturn(Optional.of(staffInFacility(999L)));

        ConflictException ex = assertThrows(ConflictException.class,
                () -> authenticationService.signup(signupRequest(STAFF_ID), "corr-4"));

        assertTrue(ex.getMessage().contains("facility"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void signup_whenStaffAlreadyHasAnAccount_isRejected() {
        when(staffMemberRepository.findById(STAFF_ID)).thenReturn(Optional.of(staffInFacility(FACILITY_ID)));
        when(userRepository.findByStaffId(STAFF_ID)).thenReturn(Optional.of(new User()));

        ConflictException ex = assertThrows(ConflictException.class,
                () -> authenticationService.signup(signupRequest(STAFF_ID), "corr-5"));

        assertTrue(ex.getMessage().contains("already has a login account"));
        verify(userRepository, never()).save(any());
    }
}
