package com.vis.controller;

import com.vis.dto.ApproveRequestDTO;
import com.vis.dto.PendingShiftRequestDTO;
import com.vis.dto.RejectRequestDTO;
import com.vis.dto.RequestDecisionResponseDTO;
import com.vis.service.ShiftRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/shift-requests")
@RequiredArgsConstructor
public class ShiftRequestReviewController {

    private final ShiftRequestService shiftRequestService;

    @GetMapping("/pending")
    public ResponseEntity<List<PendingShiftRequestDTO>> getPendingRequests(
            @RequestParam(required = false) Long facilityId,
            @RequestParam(required = false) String status,
            Authentication authentication) {
        
        Long managerUserId = extractUserId(authentication);
        log.info("Manager {} requesting pending shift requests for facility {}", managerUserId, facilityId);
        
        List<PendingShiftRequestDTO> pendingRequests = shiftRequestService.listPendingRequestsByFacility(
                facilityId, status, managerUserId);
        
        return ResponseEntity.ok(pendingRequests);
    }

    @PostMapping("/{request_id}/approve")
    public ResponseEntity<RequestDecisionResponseDTO> approveRequest(
            @PathVariable("request_id") Long requestId,
            @Valid @RequestBody ApproveRequestDTO approveRequestDTO,
            Authentication authentication) {
        
        Long managerUserId = extractUserId(authentication);
        log.info("Manager {} approving shift request {}", managerUserId, requestId);
        
        RequestDecisionResponseDTO response = shiftRequestService.approveRequest(
                requestId, managerUserId, approveRequestDTO.getDecisionNotes());
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{request_id}/reject")
    public ResponseEntity<RequestDecisionResponseDTO> rejectRequest(
            @PathVariable("request_id") Long requestId,
            @Valid @RequestBody RejectRequestDTO rejectRequestDTO,
            Authentication authentication) {
        
        Long managerUserId = extractUserId(authentication);
        log.info("Manager {} rejecting shift request {}", managerUserId, requestId);
        
        RequestDecisionResponseDTO response = shiftRequestService.rejectRequest(
                requestId, managerUserId, rejectRequestDTO.getDecisionNotes());
        
        return ResponseEntity.ok(response);
    }

    private Long extractUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof com.vis.model.User userPrincipal) {
            return userPrincipal.getId();
        }
        return 1L;
    }
}