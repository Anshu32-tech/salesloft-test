package com.vis.app.service;

import com.vis.app.dto.HolidayCreateRequest;
import com.vis.app.dto.HolidayUploadResponse;
import com.vis.app.dto.UploadError;
import com.vis.app.exception.InvalidEffectiveDateException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class HolidayUploadService {

    private final HolidayService holidayService;
    private final AuditService auditService;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_DATE;
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @Transactional
    public HolidayUploadResponse uploadHolidays(MultipartFile file, Long facilityId, 
                                               String region, String managerId) {
        HolidayUploadResponse response = new HolidayUploadResponse();
        List<UploadError> errors = new ArrayList<>();
        int uploadedCount = 0;
        int failedCount = 0;

        if (file.isEmpty()) {
            UploadError error = new UploadError();
            error.setMessage("File is empty");
            errors.add(error);
            response.setUploadedCount(0);
            response.setFailedCount(1);
            response.setErrors(errors);
            return response;
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            UploadError error = new UploadError();
            error.setMessage("File size exceeds maximum allowed size of 10MB");
            errors.add(error);
            response.setUploadedCount(0);
            response.setFailedCount(1);
            response.setErrors(errors);
            return response;
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".csv")) {
            UploadError error = new UploadError();
            error.setMessage("Only CSV files are supported");
            errors.add(error);
            response.setUploadedCount(0);
            response.setFailedCount(1);
            response.setErrors(errors);
            return response;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            
            String line;
            int rowNumber = 0;
            boolean isHeader = true;

            while ((line = reader.readLine()) != null) {
                rowNumber++;
                
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                try {
                    String[] fields = line.split(",", -1);
                    
                    if (fields.length < 4) {
                        UploadError error = new UploadError();
                        error.setRow(rowNumber);
                        error.setMessage("Insufficient columns. Expected: name,date,effective_from,effective_to");
                        errors.add(error);
                        failedCount++;
                        continue;
                    }

                    String name = fields[0].trim();
                    String dateStr = fields[1].trim();
                    String effectiveFromStr = fields[2].trim();
                    String effectiveToStr = fields.length > 3 ? fields[3].trim() : "";

                    if (name.isEmpty()) {
                        UploadError error = new UploadError();
                        error.setRow(rowNumber);
                        error.setField("name");
                        error.setMessage("Name is required");
                        errors.add(error);
                        failedCount++;
                        continue;
                    }

                    LocalDate date;
                    try {
                        date = LocalDate.parse(dateStr, DATE_FORMATTER);
                    } catch (DateTimeParseException e) {
                        UploadError error = new UploadError();
                        error.setRow(rowNumber);
                        error.setField("date");
                        error.setMessage("Invalid date format. Expected ISO date (YYYY-MM-DD)");
                        errors.add(error);
                        failedCount++;
                        continue;
                    }

                    LocalDate effectiveFrom;
                    try {
                        effectiveFrom = LocalDate.parse(effectiveFromStr, DATE_FORMATTER);
                    } catch (DateTimeParseException e) {
                        UploadError error = new UploadError();
                        error.setRow(rowNumber);
                        error.setField("effective_from");
                        error.setMessage("Invalid effective_from format. Expected ISO date (YYYY-MM-DD)");
                        errors.add(error);
                        failedCount++;
                        continue;
                    }

                    LocalDate effectiveTo = null;
                    if (!effectiveToStr.isEmpty()) {
                        try {
                            effectiveTo = LocalDate.parse(effectiveToStr, DATE_FORMATTER);
                        } catch (DateTimeParseException e) {
                            UploadError error = new UploadError();
                            error.setRow(rowNumber);
                            error.setField("effective_to");
                            error.setMessage("Invalid effective_to format. Expected ISO date (YYYY-MM-DD)");
                            errors.add(error);
                            failedCount++;
                            continue;
                        }
                    }

                    HolidayCreateRequest request = new HolidayCreateRequest();
                    request.setName(name);
                    request.setDate(date);
                    request.setEffectiveFrom(effectiveFrom);
                    request.setEffectiveTo(effectiveTo);
                    request.setRegion(region);
                    request.setFacilityId(facilityId);

                    holidayService.createHoliday(request, managerId);
                    uploadedCount++;

                } catch (InvalidEffectiveDateException e) {
                    UploadError error = new UploadError();
                    error.setRow(rowNumber);
                    error.setMessage(e.getMessage());
                    errors.add(error);
                    failedCount++;
                } catch (Exception e) {
                    UploadError error = new UploadError();
                    error.setRow(rowNumber);
                    error.setMessage("Error processing row: " + e.getMessage());
                    errors.add(error);
                    failedCount++;
                }
            }

        } catch (Exception e) {
            UploadError error = new UploadError();
            error.setMessage("Error reading file: " + e.getMessage());
            errors.add(error);
            failedCount++;
        }

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("filename", filename);
        metadata.put("uploaded_count", uploadedCount);
        metadata.put("failed_count", failedCount);
        metadata.put("facility_id", facilityId);
        metadata.put("region", region);
        
        auditService.logUpload("HOLIDAY_ENTRY", null, managerId, metadata);

        response.setUploadedCount(uploadedCount);
        response.setFailedCount(failedCount);
        response.setErrors(errors);

        return response;
    }
}