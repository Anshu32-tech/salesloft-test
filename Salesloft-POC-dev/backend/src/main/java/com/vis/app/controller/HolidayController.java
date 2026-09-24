package com.vis.app.controller;

import com.vis.app.dto.*;
import com.vis.app.service.HolidayService;
import com.vis.app.service.HolidayUploadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController("appHolidayController")
@RequestMapping("/api/reference-data/holidays")
@RequiredArgsConstructor
@PreAuthorize("hasRole('FACILITY_MANAGER')")
public class HolidayController {

    private final HolidayService holidayService;
    private final HolidayUploadService holidayUploadService;

    @PostMapping
    public ResponseEntity<HolidayResponse> createHoliday(
            @Valid @RequestBody HolidayCreateRequest request,
            Authentication authentication) {
        String managerId = authentication.getName();
        HolidayResponse response = holidayService.createHoliday(request, managerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HolidayResponse> updateHoliday(
            @PathVariable Long id,
            @Valid @RequestBody HolidayUpdateRequest request,
            Authentication authentication) {
        String managerId = authentication.getName();
        HolidayResponse response = holidayService.updateHoliday(id, request, managerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<HolidayListResponse> listHolidays(
            @RequestParam(name = "facility_id", required = false) Long facilityId,
            @RequestParam(required = false) String region,
            @RequestParam(name = "date_from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(name = "date_to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(name = "effective_on", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate effectiveOn,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            Authentication authentication) {
        String managerId = authentication.getName();
        HolidayListResponse response = holidayService.listHolidays(
                facilityId, region, dateFrom, dateTo, effectiveOn, page, pageSize, managerId);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<HolidayUploadResponse> uploadHolidays(
            @RequestParam("file") MultipartFile file,
            @RequestParam Long facilityId,
            @RequestParam String region,
            Authentication authentication) {
        String managerId = authentication.getName();
        HolidayUploadResponse response = holidayUploadService.uploadHolidays(
                file, facilityId, region, managerId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteHoliday(
            @PathVariable Long id,
            Authentication authentication) {
        String managerId = authentication.getName();
        holidayService.deleteHoliday(id, managerId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Holiday entry deleted successfully");
        response.put("deleted_id", id);
        
        return ResponseEntity.ok(response);
    }
}