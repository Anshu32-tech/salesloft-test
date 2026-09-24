package com.vis.controller;

import com.vis.dto.LogoutResponse;
import com.vis.dto.SessionValidationResponse;
import com.vis.service.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    @PostMapping("/logout")
    public ResponseEntity<LogoutResponse> logout(
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        String requestId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        
        log.info("Logout request received [correlationId: {}]", requestId);
        
        LogoutResponse response = sessionService.logout(authHeader, requestId);
        
        log.info("Logout successful [correlationId: {}]", requestId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<SessionValidationResponse> validateSession(
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        String requestId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        
        log.info("Session validation request received [correlationId: {}]", requestId);
        
        SessionValidationResponse response = sessionService.validateSession(authHeader, requestId);
        
        log.info("Session validation successful for user {} [correlationId: {}]", 
                response.getUserId(), requestId);
        
        return ResponseEntity.ok(response);
    }
}