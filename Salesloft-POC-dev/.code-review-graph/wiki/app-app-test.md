# app-app-test

## Overview

Directory-based community: backend/src/test

- **Size**: 41 nodes
- **Cohesion**: 0.0361
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AppTest | Class | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 23-265 |
| saveShiftAssignment_validData_success | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 38-53 |
| findByStaffIdAndShiftDateBetween_validRange_returnsShifts | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 55-73 |
| findOverlappingAssignments_overlappingShifts_returnsOverlaps | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 75-90 |
| findOverlappingAssignments_noOverlap_returnsEmpty | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 92-106 |
| findByFacilityIdAndShiftDateBetween_validRange_returnsShifts | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 108-121 |
| saveWeeklyRoster_validData_success | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 123-136 |
| findByFacilityIdAndWeekStartDate_existingRoster_returnsRoster | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 138-151 |
| findByFacilityIdAndWeekStartDate_notFound_returnsEmpty | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 153-160 |
| findByFacilityIdAndStatus_matchingStatus_returnsRosters | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 162-179 |
| findByFacilityIdAndWeekStartDateBetween_validRange_returnsRosters | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 181-193 |
| saveRosterShiftAssignment_validData_success | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 195-216 |
| findByRosterId_existingAssignments_returnsAssignments | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 218-239 |
| deleteByRosterId_existingAssignments_deletesAll | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 241-264 |
| AppTest | Class | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 27-130 |
| setUp | Function | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 34-42 |
| correlationIdFilter_validRequest_returns200 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 44-51 |
| globalExceptionHandler_badCredentials_returns401 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 53-65 |
| globalExceptionHandler_accessDenied_returns403 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 67-79 |
| globalExceptionHandler_illegalArgument_returns400 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 81-93 |
| globalExceptionHandler_unexpectedException_returns500 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 95-107 |
| metricsAspect_registersMetrics_success | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 109-115 |
| loggingAspect_createsInstance_success | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 117-122 |
| langGraphClient_invalidUrl_throwsException | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 124-129 |
| AppTest | Class | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 32-306 |
| setUp | Function | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 47-59 |
| getAllStaff_validRequest_returns200 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 61-72 |
| getAllStaff_emptyList_returns200 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 74-84 |
| getAllStaff_noAuth_returns401 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 86-91 |
| getAllStaff_wrongRole_returns403 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 93-99 |
| createStaff_validData_returns201 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 101-129 |
| createStaff_missingName_returns400 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 131-145 |
| createStaff_missingContact_returns400 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 147-161 |
| createStaff_invalidEmploymentStatus_returns422 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 163-181 |
| updateStaff_validData_returns200 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 183-211 |
| updateStaff_notFound_returns404 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 213-231 |
| updateStaff_missingRole_returns400 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 233-247 |
| deleteStaff_validId_returns200 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 249-261 |
| deleteStaff_notFound_returns404 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 263-273 |
| deleteStaff_conflict_returns409 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 275-285 |
| createStaff_serviceException_returns500 | Test | E:\AAVA\testing\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 287-305 |

## Execution Flows

No execution flows pass through this community.

## Dependencies

### Outgoing

- `of` (38 edge(s))
- `assertEquals` (29 edge(s))
- `jsonPath` (21 edge(s))
- `andExpect` (15 edge(s))
- `MockMvc.perform` (15 edge(s))
- `with` (15 edge(s))
- `csrf` (15 edge(s))
- `status` (15 edge(s))
- `when` (14 edge(s))
- `value` (13 edge(s))
- `getId` (12 edge(s))
- `assertNotNull` (12 edge(s))
- `StaffDTO` (11 edge(s))
- `setEmploymentStatus` (11 edge(s))
- `setName` (10 edge(s))

### Incoming

- `of` (38 edge(s))
- `assertEquals` (29 edge(s))
- `jsonPath` (21 edge(s))
- `save` (20 edge(s))
- `andExpect` (15 edge(s))
- `perform` (15 edge(s))
- `with` (15 edge(s))
- `csrf` (15 edge(s))
- `status` (15 edge(s))
- `when` (14 edge(s))
- `value` (13 edge(s))
- `getId` (12 edge(s))
- `assertNotNull` (12 edge(s))
- `StaffDTO` (10 edge(s))
- `setEmploymentStatus` (10 edge(s))
