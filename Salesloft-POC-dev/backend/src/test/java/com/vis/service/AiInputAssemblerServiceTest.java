package com.vis.service;

import com.vis.dto.LangGraphAgentRequest;
import com.vis.model.LaborLawRule;
import com.vis.model.Staff;
import com.vis.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiInputAssemblerServiceTest {

    @Mock private StaffRepository staffRepository;
    @Mock private ShiftTemplateRepository shiftTemplateRepository;
    @Mock private LaborLawRuleRepository laborLawRuleRepository;
    @Mock private HolidayCalendarRepository holidayCalendarRepository;

    private AiInputAssemblerService assemblerService;

    private static final Long FACILITY_ID = 100L;
    private static final LocalDate WEEK_START = LocalDate.of(2026, 7, 27);
    private static final LocalDate WEEK_END = WEEK_START.plusDays(6);

    @BeforeEach
    void setUp() {
        assemblerService = new AiInputAssemblerService(
                staffRepository, shiftTemplateRepository, laborLawRuleRepository, holidayCalendarRepository);

        when(shiftTemplateRepository.findByFacilityId(FACILITY_ID)).thenReturn(Collections.emptyList());
        when(laborLawRuleRepository.findByFacilityIdOrGlobal(FACILITY_ID)).thenReturn(Collections.emptyList());
        when(holidayCalendarRepository.findByFacilityIdAndDateBetween(eq(FACILITY_ID), any(), any()))
                .thenReturn(Collections.emptyList());
        when(staffRepository.findByFacilityId(FACILITY_ID)).thenReturn(Collections.emptyList());
    }

    private Staff staff(Long id, String name, boolean isActive, String employmentStatus) {
        Staff staff = new Staff();
        staff.setId(id);
        staff.setFacilityId(FACILITY_ID);
        staff.setName(name);
        staff.setRole("Nurse");
        staff.setIsActive(isActive);
        staff.setEmploymentStatus(employmentStatus);
        return staff;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> assembleAndGet(String key) {
        LangGraphAgentRequest request = assemblerService.assembleInput(
                FACILITY_ID, WEEK_START, WEEK_END, null, "corr-test");
        return (List<Map<String, Object>>) request.getInput().get(key);
    }

    @Test
    void fetchActiveStaff_deactivatedStaff_excludedFromAiCandidatePool() {
        // deactivateStaff() only flips isActive, leaving employmentStatus at "ACTIVE",
        // so filtering on employmentStatus alone would keep this person schedulable.
        Staff deactivated = staff(1L, "Deactivated Person", false, "ACTIVE");
        Staff active = staff(2L, "Active Person", true, "ACTIVE");
        when(staffRepository.findByFacilityId(FACILITY_ID)).thenReturn(List.of(deactivated, active));

        List<Map<String, Object>> activeStaff = assembleAndGet("active_staff");

        assertEquals(1, activeStaff.size());
        assertEquals(2L, activeStaff.get(0).get("id"));
        assertEquals("Active Person", activeStaff.get(0).get("name"));
    }

    @Test
    void fetchActiveStaff_terminatedEmploymentStatus_stillExcluded() {
        Staff terminated = staff(3L, "Terminated Person", true, "TERMINATED");
        when(staffRepository.findByFacilityId(FACILITY_ID)).thenReturn(List.of(terminated));

        assertTrue(assembleAndGet("active_staff").isEmpty());
    }

    @Test
    void fetchLaborLawRules_forwardsMaxConsecutiveDaysToAgent() {
        LaborLawRule rule = new LaborLawRule();
        rule.setRuleParameters("{\"max_hours_per_week\": 38, \"min_rest_hours\": 12, \"max_consecutive_days\": 4}");
        when(laborLawRuleRepository.findByFacilityIdOrGlobal(FACILITY_ID)).thenReturn(List.of(rule));

        List<Map<String, Object>> rules = assembleAndGet("labor_law_rules");

        assertEquals(1, rules.size());
        Map<String, Object> ruleMap = rules.get(0);
        assertEquals(4, ruleMap.get("max_consecutive_days"),
                "a facility's configured consecutive-day limit must reach the agent, not silently default to 6");
        assertEquals(38.0, ruleMap.get("max_hours_per_week"));
        assertEquals(12.0, ruleMap.get("min_rest_hours"));
    }
}
