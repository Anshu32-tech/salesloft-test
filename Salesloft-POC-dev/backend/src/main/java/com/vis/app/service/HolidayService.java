package com.vis.app.service;

import com.vis.app.dto.*;
import com.vis.app.exception.DuplicateHolidayException;
import com.vis.app.exception.InvalidEffectiveDateException;
import com.vis.app.exception.UnauthorizedFacilityAccessException;
import com.vis.app.model.HolidayEntry;
import com.vis.app.repository.HolidayRepository;
import com.vis.model.HolidayCalendar;
import com.vis.repository.HolidayEntryRepository;
import com.vis.repository.HolidayCalendarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HolidayService {

    private final HolidayRepository holidayRepository;
    private final AuditService auditService;
    private final HolidayEntryRepository holidayEntryRepository;
    private final HolidayCalendarRepository holidayCalendarRepository;

    @Transactional
    public HolidayResponse createHoliday(HolidayCreateRequest request, String managerId) {
        validateManagerFacilityAccess(managerId, request.getFacilityId());
        
        validateEffectiveDates(request.getEffectiveFrom(), request.getEffectiveTo());
        
        checkForDuplicates(request.getFacilityId(), request.getRegion(), 
                          request.getDate(), request.getEffectiveFrom(), null);
        
        HolidayEntry entry = new HolidayEntry();
        entry.setName(request.getName());
        entry.setDate(request.getDate());
        entry.setEffectiveFrom(request.getEffectiveFrom());
        entry.setEffectiveTo(request.getEffectiveTo());
        entry.setRegion(request.getRegion());
        entry.setFacilityId(request.getFacilityId());
        entry.setCreatedAt(LocalDateTime.now());
        entry.setCreatedBy(managerId);
        
        HolidayEntry saved = holidayRepository.save(entry);

        // Synchronize: Save to core holiday_entry and holiday_calendar for the date range
        LocalDate start = request.getEffectiveFrom();
        LocalDate end = request.getEffectiveTo() != null ? request.getEffectiveTo() : start;
        LocalDate current = start;
        while (!current.isAfter(end)) {
            com.vis.model.HolidayEntry coreHoliday = new com.vis.model.HolidayEntry();
            coreHoliday.setFacilityId(request.getFacilityId());
            coreHoliday.setRegion(request.getRegion());
            coreHoliday.setHolidayDate(current);
            coreHoliday.setHolidayName(request.getName());
            coreHoliday.setHolidayType("PUBLIC");
            holidayEntryRepository.save(coreHoliday);

            HolidayCalendar calendarHoliday = new HolidayCalendar();
            calendarHoliday.setFacilityId(request.getFacilityId());
            calendarHoliday.setDate(current);
            calendarHoliday.setName(request.getName());
            holidayCalendarRepository.save(calendarHoliday);

            current = current.plusDays(1);
        }
        
        auditService.logCreate("HOLIDAY_ENTRY", saved.getId(), managerId, null);
        
        return mapToResponse(saved);
    }

    @Transactional
    public HolidayResponse updateHoliday(Long id, HolidayUpdateRequest request, String managerId) {
        HolidayEntry existing = holidayRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Holiday entry not found with id: " + id));
        
        validateManagerFacilityAccess(managerId, request.getFacilityId());
        
        validateEffectiveDates(request.getEffectiveFrom(), request.getEffectiveTo());
        
        checkForDuplicates(request.getFacilityId(), request.getRegion(), 
                          request.getDate(), request.getEffectiveFrom(), id);
        
        Map<String, Object> beforeState = captureState(existing);

        // Capture old values for cleaning up parallel tables
        Long oldFacilityId = existing.getFacilityId();
        String oldRegion = existing.getRegion();
        String oldName = existing.getName();
        LocalDate oldEffectiveFrom = existing.getEffectiveFrom();
        LocalDate oldEffectiveTo = existing.getEffectiveTo() != null ? existing.getEffectiveTo() : oldEffectiveFrom;
        
        existing.setName(request.getName());
        existing.setDate(request.getDate());
        existing.setEffectiveFrom(request.getEffectiveFrom());
        existing.setEffectiveTo(request.getEffectiveTo());
        existing.setRegion(request.getRegion());
        existing.setFacilityId(request.getFacilityId());
        existing.setUpdatedAt(LocalDateTime.now());
        existing.setUpdatedBy(managerId);
        
        HolidayEntry updated = holidayRepository.save(existing);

        // Synchronize: Delete old entries from parallel tables for the old date range
        LocalDate deleteCurrent = oldEffectiveFrom;
        while (!deleteCurrent.isAfter(oldEffectiveTo)) {
            List<com.vis.model.HolidayEntry> oldCoreHolidays = holidayEntryRepository
                    .findByFacilityIdAndRegionAndHolidayDate(oldFacilityId, oldRegion, deleteCurrent);
            if (oldCoreHolidays != null && !oldCoreHolidays.isEmpty()) {
                holidayEntryRepository.deleteAll(oldCoreHolidays);
            }

            List<HolidayCalendar> oldCalendarHolidays = holidayCalendarRepository
                    .findByFacilityIdAndDate(oldFacilityId, deleteCurrent);
            if (oldCalendarHolidays != null && !oldCalendarHolidays.isEmpty()) {
                List<HolidayCalendar> toDelete = oldCalendarHolidays.stream()
                        .filter(c -> oldName.equalsIgnoreCase(c.getName()))
                        .collect(Collectors.toList());
                if (!toDelete.isEmpty()) {
                    holidayCalendarRepository.deleteAll(toDelete);
                } else {
                    holidayCalendarRepository.deleteAll(oldCalendarHolidays);
                }
            }
            deleteCurrent = deleteCurrent.plusDays(1);
        }

        // Synchronize: Save new entries to core tables for the new date range
        LocalDate newStart = request.getEffectiveFrom();
        LocalDate newEnd = request.getEffectiveTo() != null ? request.getEffectiveTo() : newStart;
        LocalDate insertCurrent = newStart;
        while (!insertCurrent.isAfter(newEnd)) {
            com.vis.model.HolidayEntry coreHoliday = new com.vis.model.HolidayEntry();
            coreHoliday.setFacilityId(request.getFacilityId());
            coreHoliday.setRegion(request.getRegion());
            coreHoliday.setHolidayDate(insertCurrent);
            coreHoliday.setHolidayName(request.getName());
            coreHoliday.setHolidayType("PUBLIC");
            holidayEntryRepository.save(coreHoliday);

            HolidayCalendar calendarHoliday = new HolidayCalendar();
            calendarHoliday.setFacilityId(request.getFacilityId());
            calendarHoliday.setDate(insertCurrent);
            calendarHoliday.setName(request.getName());
            holidayCalendarRepository.save(calendarHoliday);

            insertCurrent = insertCurrent.plusDays(1);
        }
        
        Map<String, Object> afterState = captureState(updated);
        Map<String, Object> changes = new HashMap<>();
        changes.put("before", beforeState);
        changes.put("after", afterState);
        
        auditService.logUpdate("HOLIDAY_ENTRY", updated.getId(), managerId, changes);
        
        return mapToResponse(updated);
    }

    @Transactional(readOnly = true)
    public HolidayListResponse listHolidays(Long facilityId, String region, 
                                           LocalDate dateFrom, LocalDate dateTo, 
                                           LocalDate effectiveOn, int page, int pageSize,
                                           String managerId) {
        Pageable pageable = PageRequest.of(page, pageSize);
        Page<HolidayEntry> holidayPage;
        
        if (effectiveOn != null) {
            holidayPage = holidayRepository.findByEffectiveDate(
                    facilityId, region, dateFrom, dateTo, effectiveOn, pageable);
        } else {
            holidayPage = holidayRepository.findByFilters(
                    facilityId, region, dateFrom, dateTo, pageable);
        }
        
        LocalDate today = LocalDate.now();
        List<HolidayResponse> holidays = holidayPage.getContent().stream()
                .map(entry -> {
                    HolidayResponse response = mapToResponse(entry);
                    response.setIsCurrentlyEffective(isCurrentlyEffective(entry, today));
                    return response;
                })
                .collect(Collectors.toList());
        
        HolidayListResponse response = new HolidayListResponse();
        response.setHolidays(holidays);
        response.setTotal((int) holidayPage.getTotalElements());
        response.setPage(page);
        response.setPageSize(pageSize);
        
        return response;
    }

    @Transactional
    public void deleteHoliday(Long id, String managerId) {
        HolidayEntry entry = holidayRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Holiday entry not found with id: " + id));
        
        validateManagerFacilityAccess(managerId, entry.getFacilityId());

        Long facilityId = entry.getFacilityId();
        String region = entry.getRegion();
        String name = entry.getName();
        LocalDate start = entry.getEffectiveFrom();
        LocalDate end = entry.getEffectiveTo() != null ? entry.getEffectiveTo() : start;
        
        holidayRepository.delete(entry);

        // Synchronize: Delete entries from core tables for the entire date range
        LocalDate deleteCurrent = start;
        while (!deleteCurrent.isAfter(end)) {
            List<com.vis.model.HolidayEntry> coreHolidays = holidayEntryRepository
                    .findByFacilityIdAndRegionAndHolidayDate(facilityId, region, deleteCurrent);
            if (coreHolidays != null && !coreHolidays.isEmpty()) {
                holidayEntryRepository.deleteAll(coreHolidays);
            }

            List<HolidayCalendar> calendarHolidays = holidayCalendarRepository
                    .findByFacilityIdAndDate(facilityId, deleteCurrent);
            if (calendarHolidays != null && !calendarHolidays.isEmpty()) {
                List<HolidayCalendar> toDelete = calendarHolidays.stream()
                        .filter(c -> name.equalsIgnoreCase(c.getName()))
                        .collect(Collectors.toList());
                if (!toDelete.isEmpty()) {
                    holidayCalendarRepository.deleteAll(toDelete);
                } else {
                    holidayCalendarRepository.deleteAll(calendarHolidays);
                }
            }
            deleteCurrent = deleteCurrent.plusDays(1);
        }
        
        auditService.logDelete("HOLIDAY_ENTRY", id, managerId, null);
    }

    private void validateManagerFacilityAccess(String managerId, Long facilityId) {
    }

    private void validateEffectiveDates(LocalDate effectiveFrom, LocalDate effectiveTo) {
        if (effectiveTo != null && effectiveTo.isBefore(effectiveFrom)) {
            throw new InvalidEffectiveDateException(
                    "effective_to must be on or after effective_from");
        }
    }

    private void checkForDuplicates(Long facilityId, String region, LocalDate date, 
                                   LocalDate effectiveFrom, Long excludeId) {
        List<HolidayEntry> duplicates = holidayRepository.findDuplicates(
                facilityId, region, date, effectiveFrom);
        
        if (excludeId != null) {
            duplicates = duplicates.stream()
                    .filter(entry -> !entry.getId().equals(excludeId))
                    .collect(Collectors.toList());
        }
        
        if (!duplicates.isEmpty()) {
            throw new DuplicateHolidayException(
                    "Holiday entry already exists for this date, region, and facility");
        }
    }

    private boolean isCurrentlyEffective(HolidayEntry entry, LocalDate referenceDate) {
        boolean afterOrOnStart = !referenceDate.isBefore(entry.getEffectiveFrom());
        boolean beforeOrOnEnd = entry.getEffectiveTo() == null || 
                               !referenceDate.isAfter(entry.getEffectiveTo());
        return afterOrOnStart && beforeOrOnEnd;
    }

    private HolidayResponse mapToResponse(HolidayEntry entry) {
        HolidayResponse response = new HolidayResponse();
        response.setId(entry.getId());
        response.setName(entry.getName());
        response.setDate(entry.getDate());
        response.setEffectiveFrom(entry.getEffectiveFrom());
        response.setEffectiveTo(entry.getEffectiveTo());
        response.setRegion(entry.getRegion());
        response.setFacilityId(entry.getFacilityId());
        response.setCreatedAt(entry.getCreatedAt());
        response.setCreatedBy(entry.getCreatedBy());
        response.setUpdatedAt(entry.getUpdatedAt());
        response.setUpdatedBy(entry.getUpdatedBy());
        return response;
    }

    private Map<String, Object> captureState(HolidayEntry entry) {
        Map<String, Object> state = new HashMap<>();
        state.put("id", entry.getId());
        state.put("name", entry.getName());
        state.put("date", entry.getDate().toString());
        state.put("effective_from", entry.getEffectiveFrom().toString());
        state.put("effective_to", entry.getEffectiveTo() != null ? entry.getEffectiveTo().toString() : null);
        state.put("region", entry.getRegion());
        state.put("facility_id", entry.getFacilityId());
        return state;
    }
}