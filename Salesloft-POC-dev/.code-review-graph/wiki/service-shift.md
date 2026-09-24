# service-shift

## Overview

Directory-based community: backend/src/main/java/com/vis/service

- **Size**: 60 nodes
- **Cohesion**: 0.0733
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AuditService | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuditService.java | 14-153 |
| logShiftCreated | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuditService.java | 21-44 |
| logShiftUpdated | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuditService.java | 46-69 |
| logShiftDeleted | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuditService.java | 71-93 |
| logRosterDraftSaved | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuditService.java | 95-123 |
| logRosterPublished | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuditService.java | 125-152 |
| AuthenticationService | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuthenticationService.java | 29-98 |
| authenticate | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuthenticationService.java | 45-97 |
| AuthorizationService | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuthorizationService.java | 14-73 |
| resolveAndValidateRole | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuthorizationService.java | 33-52 |
| validateRoleForEndpoint | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuthorizationService.java | 54-72 |
| ComplianceService | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ComplianceService.java | 15-111 |
| validateComplianceForPublish | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ComplianceService.java | 23-36 |
| checkWeeklyHoursLimit | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ComplianceService.java | 38-61 |
| checkRestPeriods | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ComplianceService.java | 63-98 |
| isConsecutiveDay | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ComplianceService.java | 100-110 |
| RosterService | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java | 26-258 |
| getRosterByWeek | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java | 38-51 |
| saveDraftRoster | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java | 53-82 |
| getRosterStatus | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java | 84-96 |
| publishRoster | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java | 98-139 |
| createNewDraftRoster | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java | 141-153 |
| updateExistingDraftRoster | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java | 155-174 |
| saveAssignments | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java | 176-195 |
| mapToRosterResponse | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java | 197-214 |
| mapToAssignmentResponse | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java | 216-226 |
| mapToStatusResponse | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java | 228-246 |
| mapToPublishResponse | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java | 248-257 |
| ScheduleService | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ScheduleService.java | 15-50 |
| getScheduleForUser | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ScheduleService.java | 22-38 |
| mapToDto | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ScheduleService.java | 40-49 |
| SessionService | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\SessionService.java | 31-143 |
| logout | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\SessionService.java | 46-78 |
| validateSession | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\SessionService.java | 80-142 |
| ShiftRequestService | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftRequestService.java | 19-82 |
| getShiftRequestsForUser | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftRequestService.java | 27-43 |
| createShiftRequest | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftRequestService.java | 45-69 |
| mapToDto | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftRequestService.java | 71-81 |
| ShiftService | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftService.java | 27-284 |
| createShift | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftService.java | 39-92 |
| updateShift | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftService.java | 94-156 |
| deleteShift | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftService.java | 158-187 |
| listShifts | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftService.java | 189-235 |
| getShift | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftService.java | 237-267 |
| mapToShiftResponse | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftService.java | 269-283 |
| StaffService | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java | 29-269 |
| createStaff | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java | 38-80 |
| listStaff | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java | 82-123 |
| updateStaff | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java | 125-188 |
| deactivateStaff | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java | 190-248 |

*... and 10 more members.*

## Execution Flows

- **getMyShiftRequests** (criticality: 0.88, depth: 2)
- **createShiftRequest** (criticality: 0.85, depth: 2)
- **login** (criticality: 0.81, depth: 3)
- **getRosterByWeek** (criticality: 0.81, depth: 3)
- **validateSession** (criticality: 0.80, depth: 2)
- **saveDraftRoster** (criticality: 0.79, depth: 3)
- **getRosterStatus** (criticality: 0.78, depth: 3)
- **publishRoster** (criticality: 0.78, depth: 4)
- **logout** (criticality: 0.77, depth: 2)
- **listStaff** (criticality: 0.75, depth: 3)
- *... and 10 more flows.*

## Dependencies

### Outgoing

- `warn` (40 edge(s))
- `info` (32 edge(s))
- `orElseThrow` (25 edge(s))
- `debug` (24 edge(s))
- `format` (24 edge(s))
- `stream` (22 edge(s))
- `now` (18 edge(s))
- `build` (17 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\exception\ForbiddenException.java::ForbiddenException` (17 edge(s))
- `toString` (13 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\repository\FacilityUserScopeRepository.java::FacilityUserScopeRepository.findByUserId` (12 edge(s))
- `equals` (12 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\ShiftAssignment.java::ShiftAssignment.getId` (11 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\FacilityUserScope.java::FacilityUserScope.getFacilityId` (11 edge(s))
- `collect` (11 edge(s))

### Incoming

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuditService.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuthenticationService.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\AuthController.java::AuthController.login` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuthorizationService.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ComplianceService.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java::RosterController.getRosterByWeek` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java::RosterController.getRosterStatus` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java::RosterController.publishRoster` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java::RosterController.saveDraftRoster` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\ScheduleService.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\ScheduleController.java::ScheduleController.getMySchedule` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\SessionService.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java::SessionController.logout` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java::SessionController.validateSession` (1 edge(s))
