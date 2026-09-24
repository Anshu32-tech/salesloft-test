package com.vis.app.controller;

import com.vis.app.dto.RosterGenerationRequestDTO;
import com.vis.app.dto.RosterGenerationResponseDTO;
import com.vis.app.service.RosterGenerationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("appRosterGenerationController")
@RequestMapping("/api/app/rosters")
public class RosterGenerationController {

    private final RosterGenerationService rosterGenerationService;

    @Autowired
    public RosterGenerationController(RosterGenerationService rosterGenerationService) {
        this.rosterGenerationService = rosterGenerationService;
    }

    @PostMapping("/generate")
    public ResponseEntity<RosterGenerationResponseDTO> generateRoster(
            @Valid @RequestBody RosterGenerationRequestDTO request) {
        
        RosterGenerationResponseDTO response = rosterGenerationService.generateRoster(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
