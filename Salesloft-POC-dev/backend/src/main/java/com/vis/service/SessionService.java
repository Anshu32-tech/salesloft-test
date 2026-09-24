package com.vis.service;

import com.vis.dto.FacilityScopeResponse;
import com.vis.dto.LogoutResponse;
import com.vis.dto.SessionValidationResponse;
import com.vis.exception.UnauthorizedException;
import com.vis.model.FacilityUserScope;
import com.vis.model.RoleMapping;
import com.vis.model.User;
import com.vis.repository.FacilityUserScopeRepository;
import com.vis.repository.RoleMappingRepository;
import com.vis.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionService {

    private final UserRepository userRepository;
    private final RoleMappingRepository roleMappingRepository;
    private final FacilityUserScopeRepository facilityUserScopeRepository;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration-minutes}")
    private long jwtExpirationMinutes;

    @Transactional
    public LogoutResponse logout(String authHeader, String correlationId) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Logout attempt with no valid session [correlationId: {}]", correlationId);
            throw new UnauthorizedException("No valid session to invalidate");
        }

        String token = authHeader.substring(7);
        
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            
            String username = claims.getSubject();
            log.info("Session invalidated for user: {} [correlationId: {}]", username, correlationId);
            
        } catch (ExpiredJwtException e) {
            log.warn("Logout attempt with expired token [correlationId: {}]", correlationId);
            throw new UnauthorizedException("Session already expired");
        } catch (SignatureException | MalformedJwtException e) {
            log.warn("Logout attempt with invalid token [correlationId: {}]", correlationId);
            throw new UnauthorizedException("Invalid session token");
        }

        return LogoutResponse.builder()
                .message("Logout successful")
                .timestamp(Instant.now().toString())
                .build();
    }

    @Transactional(readOnly = true)
    public SessionValidationResponse validateSession(String authHeader, String correlationId) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Session validation failed: no authorization header [correlationId: {}]", correlationId);
            throw new UnauthorizedException("Session expired or invalid");
        }

        String token = authHeader.substring(7);
        
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            
            String username = claims.getSubject();
            Instant expiration = claims.getExpiration().toInstant();
            
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> {
                        log.error("User not found for username: {} [correlationId: {}]", username, correlationId);
                        return new UnauthorizedException("Session expired or invalid");
                    });
            
            RoleMapping roleMapping = roleMappingRepository.findByUserId(user.getId())
                    .orElseThrow(() -> {
                        log.error("Role mapping not found for user {} [correlationId: {}]", user.getId(), correlationId);
                        return new UnauthorizedException("Session expired or invalid");
                    });
            
            Optional<FacilityUserScope> facilityScope = facilityUserScopeRepository.findByUserId(user.getId());
            
            FacilityScopeResponse facilityScopeResponse = null;
            if (facilityScope.isPresent()) {
                FacilityUserScope scope = facilityScope.get();
                facilityScopeResponse = FacilityScopeResponse.builder()
                        .facilityId(scope.getFacilityId())
                        .facilityName(scope.getFacilityName())
                        .build();
            }
            
            log.info("Session validated for user {} with role {} [correlationId: {}]", 
                    user.getId(), roleMapping.getRole(), correlationId);
            
            return SessionValidationResponse.builder()
                    .userId(user.getId())
                    .username(user.getUsername())
                    .role(roleMapping.getRole())
                    .facilityScope(facilityScopeResponse)
                    .sessionValid(true)
                    .expiresAt(expiration.toString())
                    .build();
            
        } catch (ExpiredJwtException e) {
            log.warn("Session validation failed: token expired [correlationId: {}]", correlationId);
            throw new UnauthorizedException("Session expired or invalid");
        } catch (SignatureException | MalformedJwtException e) {
            log.warn("Session validation failed: invalid token [correlationId: {}]", correlationId);
            throw new UnauthorizedException("Session expired or invalid");
        }
    }
}