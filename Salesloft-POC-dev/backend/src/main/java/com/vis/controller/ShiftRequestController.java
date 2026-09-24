package com.vis.controller;

import com.vis.dto.ShiftChangeRequestCreateDto;
import com.vis.dto.ShiftChangeRequestHistoryResponse;
import com.vis.dto.ShiftChangeRequestResponseDto;
import com.vis.model.Staff;
import com.vis.repository.StaffMemberRepository;
import com.vis.service.ShiftRequestHistoryService;
import com.vis.service.ShiftRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestController
@RequestMapping("/api/v1/shift-requests")
@RequiredArgsConstructor
public class ShiftRequestController {

    private final ShiftRequestService shiftRequestService;
    private final ShiftRequestHistoryService shiftRequestHistoryService;
    private final StaffMemberRepository staffMemberRepository;

    @PostMapping
    public ResponseEntity<ShiftChangeRequestResponseDto> createShiftRequest(
            @Valid @RequestBody ShiftChangeRequestCreateDto requestDto,
            Authentication authentication) {
        
        log.info("Received shift change request for shift ID: {} from user: {}", 
                requestDto.getShiftId(), authentication.getName());
        
        Long staffId = extractStaffId(authentication);
        ShiftChangeRequestResponseDto response = shiftRequestService.createShiftRequest(requestDto, staffId);
        
        log.info("Shift change request created successfully with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my-requests")
    public ResponseEntity<ShiftChangeRequestHistoryResponse> getMyRequests(Authentication authentication) {
        
        log.info("Fetching shift change request history for user: {}", authentication.getName());
        
        Long staffId = extractStaffId(authentication);
        ShiftChangeRequestHistoryResponse response = shiftRequestHistoryService.getRequestHistory(staffId);
        
        log.info("Retrieved {} shift change requests for staff ID: {}", response.getRequests().size(), staffId);
        return ResponseEntity.ok(response);
    }

    private Long extractStaffId(Authentication authentication) {
        String username = authentication.getName();
        if (authentication.getPrincipal() instanceof com.vis.model.User userPrincipal) {
            username = userPrincipal.getUsername();
        }
        Staff staff = staffMemberRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "User is not associated with a staff member"));
        return staff.getId();
    }
}