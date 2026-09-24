package com.vis.app.controller;

import com.vis.app.dto.*;
import com.vis.app.service.LaborLawRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.time.LocalDate;

@RestController("appLaborLawRuleController")
@RequestMapping("/api/reference-data/labor-law-rules")
@RequiredArgsConstructor
@Slf4j
public class LaborLawRuleController {

    private final LaborLawRuleService laborLawRuleService;

    @PostMapping
    @PreAuthorize("hasRole('FACILITY_MANAGER')")
    public ResponseEntity<LaborLawRuleResponse> createLaborLawRule(
            @Valid @RequestBody LaborLawRuleCreateRequest request,
            Authentication authentication) {
        
        log.info("POST /api/reference-data/labor-law-rules - Creating labor law rule");
        String actorId = authentication.getName();
        LaborLawRuleResponse response = laborLawRuleService.createLaborLawRule(request, actorId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('FACILITY_MANAGER')")
    public ResponseEntity<LaborLawRuleResponse> updateLaborLawRule(
            @PathVariable Long id,
            @Valid @RequestBody LaborLawRuleUpdateRequest request,
            Authentication authentication) {
        
        log.info("PUT /api/reference-data/labor-law-rules/{} - Updating labor law rule", id);
        String actorId = authentication.getName();
        LaborLawRuleResponse response = laborLawRuleService.updateLaborLawRule(id, request, actorId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('FACILITY_MANAGER')")
    public ResponseEntity<Page<LaborLawRuleResponse>> getLaborLawRules(
            @RequestParam(required = false) Long facilityId,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate effectiveDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate effectiveDateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        log.info("GET /api/reference-data/labor-law-rules - Fetching labor law rules");
        Page<LaborLawRuleResponse> response = laborLawRuleService.getLaborLawRules(
                facilityId, region, effectiveDateFrom, effectiveDateTo, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/lookup")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LaborLawRuleLookupResponse> lookupLaborLawRules(
            @RequestParam Long facilityId,
            @RequestParam String region,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate effectiveDate) {
        
        log.info("GET /api/reference-data/labor-law-rules/lookup - Looking up effective rules");
        LaborLawRuleLookupResponse response = laborLawRuleService.lookupEffectiveRules(facilityId, region, effectiveDate);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/upload")
    @PreAuthorize("hasRole('FACILITY_MANAGER')")
    public ResponseEntity<LaborLawRuleUploadResponse> uploadLaborLawRules(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        
        log.info("POST /api/reference-data/labor-law-rules/upload - Uploading labor law rules");
        String actorId = authentication.getName();
        LaborLawRuleUploadResponse response = laborLawRuleService.uploadLaborLawRules(file, actorId);
        return ResponseEntity.ok(response);
    }
}