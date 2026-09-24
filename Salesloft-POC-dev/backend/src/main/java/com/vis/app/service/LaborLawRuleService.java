package com.vis.app.service;

import com.vis.app.dto.*;
import com.vis.app.exception.LaborLawRuleNotFoundException;
import com.vis.app.exception.LaborLawRuleVersionConflictException;
import com.vis.app.model.LaborLawRule;
import com.vis.app.repository.LaborLawRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LaborLawRuleService {

    private final LaborLawRuleRepository laborLawRuleRepository;

    @Transactional
    public LaborLawRuleResponse createLaborLawRule(LaborLawRuleCreateRequest request, String actorId) {
        log.info("Creating labor law rule for facility {} in region {}", request.getFacilityId(), request.getRegion());

        validateEffectiveDate(request.getEffectiveDate());

        LaborLawRule rule = LaborLawRule.builder()
                .facilityId(request.getFacilityId())
                .region(request.getRegion())
                .effectiveDate(request.getEffectiveDate())
                .ruleType(request.getRuleType())
                .ruleValue(request.getRuleValue())
                .description(request.getDescription())
                .createdBy(actorId)
                .build();

        LaborLawRule savedRule = laborLawRuleRepository.save(rule);

        logAuditEvent("CREATE", savedRule.getId(), actorId, null, savedRule);

        log.info("Labor law rule created with ID {}", savedRule.getId());
        return mapToResponse(savedRule);
    }

    @Transactional
    public LaborLawRuleResponse updateLaborLawRule(Long id, LaborLawRuleUpdateRequest request, String actorId) {
        log.info("Updating labor law rule with ID {}", id);

        LaborLawRule existingRule = laborLawRuleRepository.findById(id)
                .orElseThrow(() -> new LaborLawRuleNotFoundException("Labor law rule not found with ID: " + id));

        validateEffectiveDate(request.getEffectiveDate());

        if (existingRule.getEffectiveDate().equals(request.getEffectiveDate()) &&
            existingRule.getFacilityId().equals(request.getFacilityId()) &&
            existingRule.getRegion().equals(request.getRegion())) {
            
            LaborLawRule beforeUpdate = cloneRule(existingRule);

            existingRule.setRuleType(request.getRuleType());
            existingRule.setRuleValue(request.getRuleValue());
            existingRule.setDescription(request.getDescription());
            existingRule.setUpdatedBy(actorId);
            existingRule.setUpdatedAt(LocalDateTime.now());

            LaborLawRule updatedRule = laborLawRuleRepository.save(existingRule);

            logAuditEvent("UPDATE", updatedRule.getId(), actorId, beforeUpdate, updatedRule);

            log.info("Labor law rule updated with ID {}", updatedRule.getId());
            return mapToResponse(updatedRule);
        } else {
            LaborLawRule newVersionRule = LaborLawRule.builder()
                    .facilityId(request.getFacilityId())
                    .region(request.getRegion())
                    .effectiveDate(request.getEffectiveDate())
                    .ruleType(request.getRuleType())
                    .ruleValue(request.getRuleValue())
                    .description(request.getDescription())
                    .createdBy(actorId)
                    .build();

            LaborLawRule savedNewVersion = laborLawRuleRepository.save(newVersionRule);

            logAuditEvent("UPDATE", savedNewVersion.getId(), actorId, existingRule, savedNewVersion);

            log.info("Labor law rule updated with new version ID {}", savedNewVersion.getId());
            return mapToResponse(savedNewVersion);
        }
    }

    @Transactional(readOnly = true)
    public Page<LaborLawRuleResponse> getLaborLawRules(
            Long facilityId,
            String region,
            LocalDate effectiveDateFrom,
            LocalDate effectiveDateTo,
            int page,
            int size) {
        
        log.info("Fetching labor law rules with filters - facilityId: {}, region: {}, dateFrom: {}, dateTo: {}", 
                 facilityId, region, effectiveDateFrom, effectiveDateTo);

        Pageable pageable = PageRequest.of(page, size);
        Page<LaborLawRule> rules = laborLawRuleRepository.findByFilters(
                facilityId, region, effectiveDateFrom, effectiveDateTo, pageable);

        return rules.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public LaborLawRuleLookupResponse lookupEffectiveRules(Long facilityId, String region, LocalDate effectiveDate) {
        log.info("Looking up effective labor law rules for facility {} in region {} on date {}", 
                 facilityId, region, effectiveDate);

        List<LaborLawRule> effectiveRules = laborLawRuleRepository.findEffectiveRules(facilityId, region, effectiveDate);

        if (effectiveRules.isEmpty()) {
            throw new LaborLawRuleNotFoundException(
                    String.format("No effective labor law rules found for facility %d in region %s on date %s", 
                                  facilityId, region, effectiveDate));
        }

        List<LaborLawRuleResponse> ruleResponses = effectiveRules.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return LaborLawRuleLookupResponse.builder()
                .rules(ruleResponses)
                .build();
    }

    @Transactional
    public LaborLawRuleUploadResponse uploadLaborLawRules(MultipartFile file, String actorId) {
        log.info("Processing bulk upload of labor law rules by actor {}", actorId);

        List<LaborLawRuleUploadResponse.UploadError> errors = new ArrayList<>();
        errors.add(LaborLawRuleUploadResponse.UploadError.builder()
                .row(0)
                .message("Bulk upload file schema is To Be Defined - this endpoint is not yet fully implemented")
                .build());

        return LaborLawRuleUploadResponse.builder()
                .uploadedCount(0)
                .failedCount(0)
                .errors(errors)
                .build();
    }

    private void validateEffectiveDate(LocalDate effectiveDate) {
        if (effectiveDate.isBefore(LocalDate.of(2000, 1, 1))) {
            throw new IllegalArgumentException("Effective date cannot be before year 2000");
        }
        if (effectiveDate.isAfter(LocalDate.now().plusYears(10))) {
            throw new IllegalArgumentException("Effective date cannot be more than 10 years in the future");
        }
    }

    private void logAuditEvent(String action, Long entityId, String actorId, LaborLawRule before, LaborLawRule after) {
        log.info("AUDIT: entity_type=LABOR_LAW_RULE, entity_id={}, action={}, actor_id={}, timestamp={}", 
                 entityId, action, actorId, LocalDateTime.now());
    }

    private LaborLawRule cloneRule(LaborLawRule rule) {
        return LaborLawRule.builder()
                .id(rule.getId())
                .facilityId(rule.getFacilityId())
                .region(rule.getRegion())
                .effectiveDate(rule.getEffectiveDate())
                .ruleType(rule.getRuleType())
                .ruleValue(rule.getRuleValue())
                .description(rule.getDescription())
                .createdAt(rule.getCreatedAt())
                .createdBy(rule.getCreatedBy())
                .updatedAt(rule.getUpdatedAt())
                .updatedBy(rule.getUpdatedBy())
                .build();
    }

    private LaborLawRuleResponse mapToResponse(LaborLawRule rule) {
        return LaborLawRuleResponse.builder()
                .id(rule.getId())
                .facilityId(rule.getFacilityId())
                .region(rule.getRegion())
                .effectiveDate(rule.getEffectiveDate())
                .ruleType(rule.getRuleType())
                .ruleValue(rule.getRuleValue())
                .description(rule.getDescription())
                .createdAt(rule.getCreatedAt())
                .createdBy(rule.getCreatedBy())
                .updatedAt(rule.getUpdatedAt())
                .updatedBy(rule.getUpdatedBy())
                .build();
    }
}