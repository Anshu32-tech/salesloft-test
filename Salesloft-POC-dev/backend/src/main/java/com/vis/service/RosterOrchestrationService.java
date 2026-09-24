package com.vis.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vis.client.LangGraphRosterClient;
import com.vis.dto.*;
import com.vis.exception.EntityNotFoundException;
import com.vis.model.*;
import com.vis.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RosterOrchestrationService {

    private final LangGraphRosterClient langGraphClient;
    private final RosterRepository rosterRepository;
    private final RosterShiftRepository rosterShiftRepository;
    private final RosterAiSuggestionRepository aiSuggestionRepository;
    private final RosterComplianceIssueRepository complianceIssueRepository;
    private final RosterHolidayWarningRepository holidayWarningRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public RosterGenerationResponse generateRoster(RosterGenerationRequest request) {
        log.info("Orchestrating roster generation for facility {} and week {}",
                request.getFacilityId(), request.getWeekStartDate());

        try {
            String requestPayload = objectMapper.writeValueAsString(request);

            Map<String, Object> langGraphResponse = langGraphClient.generateRoster(request);

            String responsePayload = objectMapper.writeValueAsString(langGraphResponse);

            String status = (String) langGraphResponse.getOrDefault("status", "GENERATED");

            Roster roster = Roster.builder()
                    .weekStartDate(request.getWeekStartDate())
                    .facilityId(request.getFacilityId())
                    .status(status.toUpperCase())
                    .langgraphRequestPayload(requestPayload)
                    .langgraphResponsePayload(responsePayload)
                    .build();

            Roster savedRoster = rosterRepository.save(roster);
            log.info("Roster saved with ID {}", savedRoster.getId());

            List<GeneratedShiftDto> generatedShifts = parseGeneratedShifts(langGraphResponse, savedRoster.getId());
            List<AiSuggestionDto> aiSuggestions = parseAiSuggestions(langGraphResponse, savedRoster.getId());
            List<ComplianceIssueDto> complianceIssues = parseComplianceIssues(langGraphResponse, savedRoster.getId());
            List<HolidayWarningDto> holidayWarnings = parseHolidayWarnings(langGraphResponse, savedRoster.getId());

            return RosterGenerationResponse.builder()
                    .rosterId(savedRoster.getId())
                    .weekStartDate(savedRoster.getWeekStartDate())
                    .facilityId(savedRoster.getFacilityId())
                    .generatedShifts(generatedShifts)
                    .aiSuggestions(aiSuggestions)
                    .complianceIssues(complianceIssues)
                    .holidayWarnings(holidayWarnings)
                    .generatedAt(savedRoster.getGeneratedAt())
                    .status(savedRoster.getStatus())
                    .build();

        } catch (JsonProcessingException e) {
            log.error("Error serializing roster generation request/response", e);
            throw new RuntimeException("Failed to process roster generation", e);
        } catch (Exception e) {
            log.error("Error during roster generation orchestration", e);
            throw new RuntimeException("Roster generation failed: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public RosterDetailResponse getRosterById(Long rosterId) {
        log.info("Retrieving roster {}", rosterId);

        Roster roster = rosterRepository.findById(rosterId)
                .orElseThrow(() -> new EntityNotFoundException("Roster not found with ID: " + rosterId));

        List<RosterShift> shifts = rosterShiftRepository.findByRosterId(rosterId);
        List<RosterAiSuggestion> suggestions = aiSuggestionRepository.findByRosterId(rosterId);
        List<RosterComplianceIssue> issues = complianceIssueRepository.findByRosterId(rosterId);
        List<RosterHolidayWarning> warnings = holidayWarningRepository.findByRosterId(rosterId);

        return RosterDetailResponse.builder()
                .rosterId(roster.getId())
                .weekStartDate(roster.getWeekStartDate())
                .facilityId(roster.getFacilityId())
                .generatedShifts(mapShiftsToDto(shifts))
                .aiSuggestions(mapSuggestionsToDto(suggestions))
                .complianceIssues(mapIssuesToDto(issues))
                .holidayWarnings(mapWarningsToDto(warnings))
                .generatedAt(roster.getGeneratedAt())
                .status(roster.getStatus())
                .build();
    }

    @Transactional(readOnly = true)
    public RosterListResponse getRosters(Long facilityId, LocalDate weekStartDate, String status) {
        log.info("Retrieving rosters with filters - facility: {}, week: {}, status: {}",
                facilityId, weekStartDate, status);

        List<Roster> rosters;
        if (facilityId != null && weekStartDate != null && status != null) {
            rosters = rosterRepository.findByFacilityIdAndWeekStartDateAndStatus(facilityId, weekStartDate, status);
        } else if (facilityId != null && weekStartDate != null) {
            rosters = rosterRepository.findByFacilityIdAndWeekStartDate(facilityId, weekStartDate);
        } else if (facilityId != null) {
            rosters = rosterRepository.findByFacilityId(facilityId);
        } else if (status != null) {
            rosters = rosterRepository.findByStatus(status);
        } else {
            rosters = rosterRepository.findAll();
        }

        List<RosterSummaryDto> summaries = rosters.stream()
                .map(this::mapToSummary)
                .collect(Collectors.toList());

        return RosterListResponse.builder()
                .rosters(summaries)
                .totalCount(summaries.size())
                .build();
    }

    private List<GeneratedShiftDto> parseGeneratedShifts(Map<String, Object> response, Long rosterId) {
        List<Map<String, Object>> shiftsData = (List<Map<String, Object>>) response.get("generatedShifts");
        if (shiftsData == null) {
            return List.of();
        }

        List<GeneratedShiftDto> shifts = new ArrayList<>();
        for (Map<String, Object> shiftData : shiftsData) {
            RosterShift shift = RosterShift.builder()
                    .rosterId(rosterId)
                    .staffId(((Number) shiftData.get("staffId")).longValue())
                    .startTime(LocalDateTime.parse((String) shiftData.get("startTime")))
                    .endTime(LocalDateTime.parse((String) shiftData.get("endTime")))
                    .shiftType((String) shiftData.get("shiftType"))
                    .isHoliday((Boolean) shiftData.getOrDefault("isHoliday", false))
                    .build();

            rosterShiftRepository.save(shift);

            shifts.add(GeneratedShiftDto.builder()
                    .staffId(shift.getStaffId())
                    .staffName((String) shiftData.getOrDefault("staffName", "Staff " + shift.getStaffId()))
                    .startTime(shift.getStartTime())
                    .endTime(shift.getEndTime())
                    .shiftType(shift.getShiftType())
                    .isHoliday(shift.getIsHoliday())
                    .build());
        }

        return shifts;
    }

    private List<AiSuggestionDto> parseAiSuggestions(Map<String, Object> response, Long rosterId) {
        List<Map<String, Object>> suggestionsData = (List<Map<String, Object>>) response.get("aiSuggestions");
        if (suggestionsData == null) {
            return List.of();
        }

        List<AiSuggestionDto> suggestions = new ArrayList<>();
        for (Map<String, Object> suggestionData : suggestionsData) {
            List<Number> affectedIds = (List<Number>) suggestionData.getOrDefault("affectedStaffIds", List.of());
            Long[] affectedStaffIds = affectedIds.stream()
                    .map(Number::longValue)
                    .toArray(Long[]::new);

            RosterAiSuggestion suggestion = RosterAiSuggestion.builder()
                    .rosterId(rosterId)
                    .suggestionType((String) suggestionData.get("type"))
                    .message((String) suggestionData.get("message"))
                    .affectedStaffIds(affectedStaffIds)
                    .build();

            aiSuggestionRepository.save(suggestion);

            suggestions.add(AiSuggestionDto.builder()
                    .type(suggestion.getSuggestionType())
                    .message(suggestion.getMessage())
                    .affectedStaffIds(Arrays.asList(affectedStaffIds))
                    .build());
        }

        return suggestions;
    }

    private List<ComplianceIssueDto> parseComplianceIssues(Map<String, Object> response, Long rosterId) {
        List<Map<String, Object>> issuesData = (List<Map<String, Object>>) response.get("complianceIssues");
        if (issuesData == null) {
            return List.of();
        }

        List<ComplianceIssueDto> issues = new ArrayList<>();
        for (Map<String, Object> issueData : issuesData) {
            List<Number> affectedIds = (List<Number>) issueData.getOrDefault("affectedStaffIds", List.of());
            Long[] affectedStaffIds = affectedIds.stream()
                    .map(Number::longValue)
                    .toArray(Long[]::new);

            RosterComplianceIssue issue = RosterComplianceIssue.builder()
                    .rosterId(rosterId)
                    .issueType((String) issueData.get("type"))
                    .severity((String) issueData.get("severity"))
                    .message((String) issueData.get("message"))
                    .affectedStaffIds(affectedStaffIds)
                    .build();

            complianceIssueRepository.save(issue);

            issues.add(ComplianceIssueDto.builder()
                    .type(issue.getIssueType())
                    .severity(issue.getSeverity())
                    .message(issue.getMessage())
                    .affectedStaffIds(Arrays.asList(affectedStaffIds))
                    .build());
        }

        return issues;
    }

    private List<HolidayWarningDto> parseHolidayWarnings(Map<String, Object> response, Long rosterId) {
        List<Map<String, Object>> warningsData = (List<Map<String, Object>>) response.get("holidayWarnings");
        if (warningsData == null) {
            return List.of();
        }

        List<HolidayWarningDto> warnings = new ArrayList<>();
        for (Map<String, Object> warningData : warningsData) {
            RosterHolidayWarning warning = RosterHolidayWarning.builder()
                    .rosterId(rosterId)
                    .holidayDate(LocalDate.parse((String) warningData.get("date")))
                    .holidayName((String) warningData.get("holidayName"))
                    .message((String) warningData.get("message"))
                    .insufficientCoverage((Boolean) warningData.getOrDefault("insufficientCoverage", false))
                    .build();

            holidayWarningRepository.save(warning);

            warnings.add(HolidayWarningDto.builder()
                    .date(warning.getHolidayDate())
                    .holidayName(warning.getHolidayName())
                    .message(warning.getMessage())
                    .insufficientCoverage(warning.getInsufficientCoverage())
                    .build());
        }

        return warnings;
    }

    private List<GeneratedShiftDto> mapShiftsToDto(List<RosterShift> shifts) {
        return shifts.stream()
                .map(shift -> GeneratedShiftDto.builder()
                        .staffId(shift.getStaffId())
                        .staffName("Staff " + shift.getStaffId())
                        .startTime(shift.getStartTime())
                        .endTime(shift.getEndTime())
                        .shiftType(shift.getShiftType())
                        .isHoliday(shift.getIsHoliday())
                        .build())
                .collect(Collectors.toList());
    }

    private List<AiSuggestionDto> mapSuggestionsToDto(List<RosterAiSuggestion> suggestions) {
        return suggestions.stream()
                .map(suggestion -> AiSuggestionDto.builder()
                        .type(suggestion.getSuggestionType())
                        .message(suggestion.getMessage())
                        .affectedStaffIds(Arrays.asList(suggestion.getAffectedStaffIds()))
                        .build())
                .collect(Collectors.toList());
    }

    private List<ComplianceIssueDto> mapIssuesToDto(List<RosterComplianceIssue> issues) {
        return issues.stream()
                .map(issue -> ComplianceIssueDto.builder()
                        .type(issue.getIssueType())
                        .severity(issue.getSeverity())
                        .message(issue.getMessage())
                        .affectedStaffIds(Arrays.asList(issue.getAffectedStaffIds()))
                        .build())
                .collect(Collectors.toList());
    }

    private List<HolidayWarningDto> mapWarningsToDto(List<RosterHolidayWarning> warnings) {
        return warnings.stream()
                .map(warning -> HolidayWarningDto.builder()
                        .date(warning.getHolidayDate())
                        .holidayName(warning.getHolidayName())
                        .message(warning.getMessage())
                        .insufficientCoverage(warning.getInsufficientCoverage())
                        .build())
                .collect(Collectors.toList());
    }

    private RosterSummaryDto mapToSummary(Roster roster) {
        int shiftCount = rosterShiftRepository.findByRosterId(roster.getId()).size();

        return RosterSummaryDto.builder()
                .rosterId(roster.getId())
                .weekStartDate(roster.getWeekStartDate())
                .facilityId(roster.getFacilityId())
                .facilityName("Facility " + roster.getFacilityId())
                .status(roster.getStatus())
                .generatedAt(roster.getGeneratedAt())
                .shiftCount(shiftCount)
                .build();
    }
}