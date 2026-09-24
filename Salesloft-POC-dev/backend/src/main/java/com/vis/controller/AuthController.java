package com.vis.controller;

import com.vis.dto.LoginRequest;
import com.vis.dto.LoginResponse;
import com.vis.dto.SignupRequest;
import com.vis.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest loginRequest,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {
        
        String requestId = correlationId != null ? correlationId : UUID.randomUUID().toString();
        
        log.info("Login attempt for username: {} [correlationId: {}]", 
                loginRequest.getUsername(), requestId);
        
        LoginResponse response = authenticationService.authenticate(loginRequest, requestId);
        
        log.info("Login successful for username: {} [correlationId: {}]", 
                loginRequest.getUsername(), requestId);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/signup")
    public ResponseEntity<LoginResponse> signup(
            @Valid @RequestBody SignupRequest signupRequest,
            @RequestHeader(value = "X-Correlation-ID", required = false) String correlationId) {

        String requestId = correlationId != null ? correlationId : UUID.randomUUID().toString();

        log.info("Signup attempt for username: {} [correlationId: {}]",
                signupRequest.getUsername(), requestId);

        LoginResponse response = authenticationService.signup(signupRequest, requestId);

        log.info("Signup successful for username: {} [correlationId: {}]",
                signupRequest.getUsername(), requestId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}