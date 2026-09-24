package com.vis.security;

import com.vis.exception.UnauthorizedException;
import com.vis.model.User;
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
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityContextHelper {

    private final UserRepository userRepository;

    @Value("${jwt.secret}")
    private String jwtSecret;

    public UUID extractUserUuidFromToken(String authHeader, String correlationId) {
        Long userId = extractUserIdFromToken(authHeader, correlationId);
        return new UUID(0L, userId != null ? userId : 0L);
    }

    public UUID extractUserUuidFromToken(String authHeader) {
        return extractUserUuidFromToken(authHeader, null);
    }

    public Long extractUserIdFromToken(String authHeader, String correlationId) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or invalid authorization header [correlationId: {}]", correlationId);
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
            
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> {
                        log.error("User not found for username: {} [correlationId: {}]", username, correlationId);
                        return new UnauthorizedException("Session expired or invalid");
                    });
            
            return user.getId();
            
        } catch (ExpiredJwtException e) {
            log.warn("Token expired [correlationId: {}]", correlationId);
            throw new UnauthorizedException("Session expired or invalid");
        } catch (SignatureException | MalformedJwtException e) {
            log.warn("Invalid token [correlationId: {}]", correlationId);
            throw new UnauthorizedException("Session expired or invalid");
        }
    }

    public Long extractUserIdFromToken(String authHeader) {
        return extractUserIdFromToken(authHeader, null);
    }
}