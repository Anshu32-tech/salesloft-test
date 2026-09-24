# vis-app-test

## Overview

Directory-based community: backend/src/test

- **Size**: 41 nodes
- **Cohesion**: 0.0256
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AppTest | Class | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 31-390 |
| setUp | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 65-68 |
| postShift_validData_returns201 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 70-102 |
| postShift_invalidData_returns400 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 104-119 |
| putShift_validData_returns200 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 121-152 |
| deleteShift_existingId_returns200 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 154-165 |
| getShift_existingId_returns200 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 167-190 |
| getShifts_withFilters_returns200 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 192-222 |
| postRosterGenerate_validData_returns201 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 224-267 |
| postRosterGenerate_missingRequiredFields_returns400 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 269-284 |
| getRoster_existingId_returns200 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 286-309 |
| getRosters_withFilters_returns200 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 311-339 |
| createShift_overlapDetected_throwsOverlapException | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 341-369 |
| updateShift_notFound_throwsEntityNotFoundException | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\AppTest.java | 371-389 |
| AppTest | Class | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 27-130 |
| setUp | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 34-42 |
| correlationIdFilter_validRequest_returns200 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 44-51 |
| globalExceptionHandler_badCredentials_returns401 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 53-65 |
| globalExceptionHandler_accessDenied_returns403 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 67-79 |
| globalExceptionHandler_illegalArgument_returns400 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 81-93 |
| globalExceptionHandler_unexpectedException_returns500 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 95-107 |
| metricsAspect_registersMetrics_success | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 109-115 |
| loggingAspect_createsInstance_success | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 117-122 |
| langGraphClient_invalidUrl_throwsException | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\app\AppTest.java | 124-129 |
| AppTest | Class | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 32-306 |
| setUp | Function | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 47-59 |
| getAllStaff_validRequest_returns200 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 61-72 |
| getAllStaff_emptyList_returns200 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 74-84 |
| getAllStaff_noAuth_returns401 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 86-91 |
| getAllStaff_wrongRole_returns403 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 93-99 |
| createStaff_validData_returns201 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 101-129 |
| createStaff_missingName_returns400 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 131-145 |
| createStaff_missingContact_returns400 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 147-161 |
| createStaff_invalidEmploymentStatus_returns422 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 163-181 |
| updateStaff_validData_returns200 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 183-211 |
| updateStaff_notFound_returns404 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 213-231 |
| updateStaff_missingRole_returns400 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 233-247 |
| deleteStaff_validId_returns200 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 249-261 |
| deleteStaff_notFound_returns404 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 263-273 |
| deleteStaff_conflict_returns409 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 275-285 |
| createStaff_serviceException_returns500 | Test | C:\Users\abhinav.pandey.ASCENDION\Salesloft-POC\backend\src\test\java\com\vis\roster\AppTest.java | 287-305 |

## Execution Flows

No execution flows pass through this community.

## Dependencies

### Outgoing

- `jsonPath` (39 edge(s))
- `of` (37 edge(s))
- `value` (31 edge(s))
- `status` (28 edge(s))
- `andExpect` (25 edge(s))
- `MockMvc.perform` (25 edge(s))
- `when` (24 edge(s))
- `build` (19 edge(s))
- `builder` (19 edge(s))
- `thenReturn` (18 edge(s))
- `any` (16 edge(s))
- `with` (15 edge(s))
- `csrf` (15 edge(s))
- `facilityId` (14 edge(s))
- `content` (13 edge(s))

### Incoming

- `jsonPath` (39 edge(s))
- `of` (37 edge(s))
- `value` (31 edge(s))
- `status` (28 edge(s))
- `andExpect` (25 edge(s))
- `perform` (25 edge(s))
- `when` (24 edge(s))
- `build` (19 edge(s))
- `builder` (19 edge(s))
- `thenReturn` (18 edge(s))
- `any` (16 edge(s))
- `with` (15 edge(s))
- `csrf` (15 edge(s))
- `facilityId` (14 edge(s))
- `content` (13 edge(s))
