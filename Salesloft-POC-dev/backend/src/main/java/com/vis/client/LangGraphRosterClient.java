package com.vis.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vis.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class LangGraphRosterClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${agent.service.url:http://localhost:8000}")
    private String agentServiceUrl;

    public Map<String, Object> generateRoster(RosterGenerationRequest request) {
        log.info("Calling LangGraph roster generation workflow for facility {} and week {}",
                request.getFacilityId(), request.getWeekStartDate());

        try {
            String url = agentServiceUrl + "/agents/roster_generation";

            Map<String, Object> payload = new HashMap<>();
            payload.put("weekStartDate", request.getWeekStartDate().toString());
            payload.put("facilityId", request.getFacilityId());
            payload.put("staffAvailability", convertStaffAvailability(request.getStaffAvailability()));
            payload.put("laborLawConstraints", convertLaborLawConstraints(request.getLaborLawConstraints()));
            payload.put("regionalHolidays", convertRegionalHolidays(request.getRegionalHolidays()));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.info("LangGraph roster generation completed successfully");
                return response.getBody();
            } else {
                log.error("LangGraph roster generation failed with status: {}", response.getStatusCode());
                throw new RuntimeException("LangGraph workflow execution failed");
            }

        } catch (Exception e) {
            log.error("Error calling LangGraph roster generation workflow", e);
            throw new RuntimeException("LangGraph workflow execution failed: " + e.getMessage(), e);
        }
    }

    private List<Map<String, Object>> convertStaffAvailability(List<StaffAvailabilityDto> staffAvailability) {
        return staffAvailability.stream()
                .map(sa -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("staffId", sa.getStaffId());
                    map.put("availableDates", sa.getAvailableDates() != null ?
                            sa.getAvailableDates().stream().map(Object::toString).collect(Collectors.toList()) :
                            List.of());
                    map.put("unavailableDates", sa.getUnavailableDates() != null ?
                            sa.getUnavailableDates().stream().map(Object::toString).collect(Collectors.toList()) :
                            List.of());
                    return map;
                })
                .collect(Collectors.toList());
    }

    private Map<String, Object> convertLaborLawConstraints(LaborLawConstraintsDto constraints) {
        Map<String, Object> map = new HashMap<>();
        map.put("maxHoursPerWeek", constraints.getMaxHoursPerWeek());
        map.put("minRestHoursBetweenShifts", constraints.getMinRestHoursBetweenShifts());
        map.put("maxConsecutiveDays", constraints.getMaxConsecutiveDays());
        return map;
    }

    private List<Map<String, Object>> convertRegionalHolidays(List<RegionalHolidayDto> holidays) {
        return holidays.stream()
                .map(h -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("date", h.getDate().toString());
                    map.put("name", h.getName());
                    return map;
                })
                .collect(Collectors.toList());
    }
}