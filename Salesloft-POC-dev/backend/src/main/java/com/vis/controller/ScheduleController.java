package com.vis.controller;

import com.vis.dto.ScheduleResponseDTO;
import com.vis.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Slf4j
@RestController
@RequestMapping("/api/v1/schedule")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping("/my-upcoming-shifts")
    public ResponseEntity<ScheduleResponseDTO> getMyUpcomingShifts(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = null;
        if (authentication != null) {
            if (authentication.getPrincipal() instanceof com.vis.model.User userPrincipal) {
                username = userPrincipal.getUsername();
            } else {
                username = authentication.getName();
            }
        }

        log.info("GET /api/schedule/my-upcoming-shifts - User: {}, startDate: {}, endDate: {}",
                username, startDate, endDate);

        ScheduleResponseDTO response = scheduleService.getMyUpcomingShifts(username, startDate, endDate);

        return ResponseEntity.ok(response);
    }
}