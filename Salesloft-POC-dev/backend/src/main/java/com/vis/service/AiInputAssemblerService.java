package com.vis.service;

import com.vis.dto.LangGraphAgentRequest;
import com.vis.repository.*;
import com.vis.model.Staff;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiInputAssemblerService {

    private final StaffRepository staffRepository;
    private final ShiftTemplateRepository shiftTemplateRepository;
    private final LaborLawRuleRepository laborLawRuleRepository;
    private final HolidayCalendarRepository holidayCalendarRepository;

    @Transactional(readOnly = true)
    public LangGraphAgentRequest assembleInput(
            Long facilityId,
            LocalDate targetWeekStart,
            LocalDate targetWeekEnd,
            Map<String, Object> managerConstraints,
            String correlationId) {

        log.debug("Assembling AI input for facility {} week {}-{} [correlationId: {}]",
                facilityId, targetWeekStart, targetWeekEnd, correlationId);

        Map<String, Object> input = new HashMap<>();
        input.put("facility_id", facilityId);
        input.put("target_week_start", targetWeekStart.toString());
        input.put("target_week_end", targetWeekEnd.toString());

        List<Map<String, Object>> activeStaff = fetchActiveStaff(facilityId, correlationId);
        input.put("active_staff", activeStaff);

        List<Map<String, Object>> shiftTemplates = fetchShiftTemplates(facilityId, correlationId);
        input.put("shift_templates", shiftTemplates);

        List<Map<String, Object>> laborLawRules = fetchLaborLawRules(facilityId, correlationId);
        input.put("labor_law_rules", laborLawRules);

        List<Map<String, Object>> holidayCalendar = fetchHolidayCalendar(facilityId, targetWeekStart, targetWeekEnd, correlationId);
        input.put("holiday_calendar", holidayCalendar);

        if (managerConstraints != null && !managerConstraints.isEmpty()) {
            input.put("manager_constraints", managerConstraints);
        } else {
            input.put("manager_constraints", null);
        }

        LangGraphAgentRequest request = new LangGraphAgentRequest();
        request.setInput(input);

        log.debug("AI input assembled: {} staff, {} shift templates, {} labor law rules, {} holidays [correlationId: {}]",
                activeStaff.size(), shiftTemplates.size(), laborLawRules.size(), holidayCalendar.size(), correlationId);

        return request;
    }

    private List<Map<String, Object>> fetchActiveStaff(Long facilityId, String correlationId) {
        log.debug("Fetching active staff for facility {} [correlationId: {}]", facilityId, correlationId);

        // Filter on isActive - that's the flag deactivateStaff() flips, so it's the
        // authoritative signal for whether a staff member is schedulable.
        return staffRepository.findByFacilityId(facilityId).stream()
                .filter(staff -> Boolean.TRUE.equals(staff.getIsActive()))
                .filter(staff -> "ACTIVE".equalsIgnoreCase(staff.getEmploymentStatus()))
                .map(staff -> {
                    Map<String, Object> staffMap = new HashMap<>();
                    staffMap.put("id", staff.getId());
                    staffMap.put("name", staff.getName());
                    staffMap.put("role", staff.getRole());
                    staffMap.put("skills", staff.getSkills() != null ? staff.getSkills() : Collections.emptyList());
                    staffMap.put("availability", staff.getAvailability() != null ? staff.getAvailability() : Collections.emptyMap());
                    staffMap.put("contract_hours", staff.getContractHours() != null ? staff.getContractHours() : 40.0);
                    return staffMap;
                })
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> fetchShiftTemplates(Long facilityId, String correlationId) {
        log.debug("Fetching shift templates for facility {} [correlationId: {}]", facilityId, correlationId);

        return shiftTemplateRepository.findByFacilityId(facilityId).stream()
                .map(template -> {
                    Map<String, Object> templateMap = new HashMap<>();
                    templateMap.put("id", template.getId());
                    templateMap.put("name", template.getName());
                    templateMap.put("start_time", template.getStartTime().toString());
                    templateMap.put("end_time", template.getEndTime().toString());
                    templateMap.put("required_role", template.getRequiredRole());
                    templateMap.put("required_skills", template.getRequiredSkills() != null ? template.getRequiredSkills() : Collections.emptyList());
                    return templateMap;
                })
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> fetchLaborLawRules(Long facilityId, String correlationId) {
        log.debug("Fetching labor law rules for facility {} [correlationId: {}]", facilityId, correlationId);

        return laborLawRuleRepository.findByFacilityIdOrGlobal(facilityId).stream()
                .map(rule -> {
                    Map<String, Object> ruleMap = new HashMap<>();
                    ruleMap.put("rule_type", rule.getRuleType());
                    ruleMap.put("max_hours_per_day", rule.getMaxHoursPerDay());
                    ruleMap.put("max_hours_per_week", rule.getMaxHoursPerWeek());
                    ruleMap.put("min_rest_hours", rule.getMinRestHours());
                    ruleMap.put("max_consecutive_days", rule.getMaxConsecutiveDays());
                    ruleMap.put("weekly_off_hours", rule.getWeeklyOffHours());
                    ruleMap.put("break_after_hours", rule.getBreakAfterHours());
                    ruleMap.put("break_duration_mins", rule.getBreakDurationMins());
                    ruleMap.put("max_spread_over", rule.getMaxSpreadOver());
                    ruleMap.put("urgent_spread_over", rule.getUrgentSpreadOver());
                    ruleMap.put("description", rule.getDescription());
                    return ruleMap;
                })
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> fetchHolidayCalendar(Long facilityId, LocalDate weekStart, LocalDate weekEnd, String correlationId) {
        log.debug("Fetching holiday calendar for facility {} week {}-{} [correlationId: {}]",
                facilityId, weekStart, weekEnd, correlationId);

        return holidayCalendarRepository.findByFacilityIdAndDateBetween(facilityId, weekStart, weekEnd).stream()
                .map(holiday -> {
                    Map<String, Object> holidayMap = new HashMap<>();
                    holidayMap.put("date", holiday.getDate().toString());
                    holidayMap.put("name", holiday.getName());
                    holidayMap.put("facility_id", holiday.getFacilityId());
                    return holidayMap;
                })
                .collect(Collectors.toList());
    }
}