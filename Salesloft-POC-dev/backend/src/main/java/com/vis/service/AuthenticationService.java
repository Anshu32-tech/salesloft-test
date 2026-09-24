package com.vis.service;

import com.vis.dto.FacilityScopeDto;
import com.vis.dto.LoginRequest;
import com.vis.dto.LoginResponse;
import com.vis.dto.SignupRequest;
import com.vis.exception.ConflictException;
import com.vis.exception.InvalidCredentialsException;
import com.vis.exception.EntityNotFoundException;
import com.vis.model.FacilityUserScope;
import com.vis.model.RoleMapping;
import com.vis.model.Staff;
import com.vis.model.User;
import com.vis.repository.FacilityUserScopeRepository;
import com.vis.repository.RoleMappingRepository;
import com.vis.repository.StaffMemberRepository;
import com.vis.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final RoleMappingRepository roleMappingRepository;
    private final FacilityUserScopeRepository facilityUserScopeRepository;
    private final StaffMemberRepository staffMemberRepository;
    private final AuthorizationService authorizationService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Validates the optional staff record a signup wants to claim. The account may only be
     * linked to a staff member in the facility it is scoped to, and only if no other account
     * already represents that person.
     */
    private Long resolveStaffId(SignupRequest signupRequest, String correlationId) {
        Long staffId = signupRequest.getStaffId();
        if (staffId == null) {
            return null;
        }

        Staff staff = staffMemberRepository.findById(staffId)
                .orElseThrow(() -> {
                    log.warn("Signup failed: staff member {} not found [correlationId: {}]", staffId, correlationId);
                    return new EntityNotFoundException("Staff member not found: " + staffId);
                });

        if (!staff.getFacilityId().equals(signupRequest.getFacilityId())) {
            log.warn("Signup failed: staff member {} belongs to facility {}, not {} [correlationId: {}]",
                    staffId, staff.getFacilityId(), signupRequest.getFacilityId(), correlationId);
            throw new ConflictException("Staff member does not belong to the requested facility");
        }

        userRepository.findByStaffId(staffId).ifPresent(existing -> {
            log.warn("Signup failed: staff member {} is already linked to an account [correlationId: {}]",
                    staffId, correlationId);
            throw new ConflictException("Staff member already has a login account");
        });

        return staffId;
    }

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration-minutes}")
    private long jwtExpirationMinutes;

    @Transactional(readOnly = true)
    public LoginResponse authenticate(LoginRequest loginRequest, String correlationId) {
        // Fetch user by username
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> {
                    log.warn("Authentication failed: user not found [correlationId: {}]", correlationId);
                    return new InvalidCredentialsException("Invalid username or password");
                });

        // Verify password using BCrypt
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())) {
            log.warn("Authentication failed: invalid password for user {} [correlationId: {}]", 
                    user.getUsername(), correlationId);
            throw new InvalidCredentialsException("Invalid username or password");
        }

        // Resolve and validate role
        RoleMapping roleMapping = authorizationService.resolveAndValidateRole(user.getId(), correlationId);

        // Fetch facility scope
        FacilityUserScope facilityScope = facilityUserScopeRepository.findByUserId(user.getId())
                .orElseThrow(() -> {
                    log.error("Facility scope not found for user {} [correlationId: {}]", 
                            user.getId(), correlationId);
                    return new InvalidCredentialsException("User configuration incomplete");
                });

        // Generate signed JWT token
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Instant expiresAt = Instant.now().plus(jwtExpirationMinutes, ChronoUnit.MINUTES);
        
        String token = Jwts.builder()
                .setSubject(user.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(Date.from(expiresAt))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        log.info("JWT token generated for user {} with role {} [correlationId: {}]", 
                user.getUsername(), roleMapping.getRole(), correlationId);

        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .role(roleMapping.getRole())
                .facilityScope(FacilityScopeDto.builder()
                        .facilityId(facilityScope.getFacilityId())
                        .facilityName(facilityScope.getFacilityName())
                        .build())
                .token(token)
                .expiresAt(expiresAt)
                .build();
    }

    @Transactional
    public LoginResponse signup(SignupRequest signupRequest, String correlationId) {
        if (userRepository.findByUsername(signupRequest.getUsername()).isPresent()) {
            log.warn("Signup failed: username already exists [correlationId: {}]", correlationId);
            throw new ConflictException("Username is already taken");
        }

        if (!AuthorizationService.isSupportedRole(signupRequest.getRole())) {
            log.warn("Signup failed: unsupported role {} [correlationId: {}]", signupRequest.getRole(), correlationId);
            throw new IllegalArgumentException(
                    "Role must be one of: " + AuthorizationService.getSupportedRoles());
        }

        Long staffId = resolveStaffId(signupRequest, correlationId);

        User user = User.builder()
                .username(signupRequest.getUsername())
                .passwordHash(passwordEncoder.encode(signupRequest.getPassword()))
                .staffId(staffId)
                .build();
        user = userRepository.save(user);

        RoleMapping roleMapping = RoleMapping.builder()
                .userId(user.getId())
                .role(signupRequest.getRole())
                .build();
        roleMapping = roleMappingRepository.save(roleMapping);

        FacilityUserScope facilityScope = FacilityUserScope.builder()
                .userId(user.getId())
                .facilityId(signupRequest.getFacilityId())
                .facilityName(signupRequest.getFacilityName())
                .build();
        facilityScope = facilityUserScopeRepository.save(facilityScope);

        log.info("Signup successful for username: {} with role {} [correlationId: {}]",
                user.getUsername(), roleMapping.getRole(), correlationId);

        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Instant expiresAt = Instant.now().plus(jwtExpirationMinutes, ChronoUnit.MINUTES);

        String token = Jwts.builder()
                .setSubject(user.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(Date.from(expiresAt))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .role(roleMapping.getRole())
                .facilityScope(FacilityScopeDto.builder()
                        .facilityId(facilityScope.getFacilityId())
                        .facilityName(facilityScope.getFacilityName())
                        .build())
                .token(token)
                .expiresAt(expiresAt)
                .build();
    }
}