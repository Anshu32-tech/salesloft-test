package com.vis.app.controller;

import com.vis.app.service.RosterExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController("appRosterExportController")
@RequestMapping("/api/v1/rosters")
public class RosterExportController {

    private final RosterExportService rosterExportService;

    @Autowired
    public RosterExportController(RosterExportService rosterExportService) {
        this.rosterExportService = rosterExportService;
    }

    @PostMapping("/{rosterId}/export")
    @PreAuthorize("hasRole('FACILITY_MANAGER')")
    public ResponseEntity<Resource> exportRoster(
            @PathVariable Long rosterId,
            Authentication authentication) {
        
        // authentication.getName() renders the whole principal for this filter's token, so
        // resolve the username explicitly rather than writing an object dump to the audit log.
        String actorId = resolveActorId(authentication);

        byte[] csvData = rosterExportService.exportRosterToCsv(rosterId, actorId);
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = String.format("roster_%d_%s.csv", rosterId, timestamp);
        
        ByteArrayResource resource = new ByteArrayResource(csvData);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .contentLength(csvData.length)
                .body(resource);
    }

    private String resolveActorId(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        if (principal instanceof com.vis.model.User user) {
            return user.getUsername();
        }
        return authentication.getName();
    }
}