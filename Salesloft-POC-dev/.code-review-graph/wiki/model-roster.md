# model-roster

## Overview

Directory-based community: backend/src/main/java/com/vis/model

- **Size**: 14 nodes
- **Cohesion**: 0.0349
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AuditEvent | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\AuditEvent.java | 11-53 |
| onCreate | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\AuditEvent.java | 47-52 |
| FacilityUserScope | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\FacilityUserScope.java | 12-36 |
| RoleMapping | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\RoleMapping.java | 12-33 |
| RosterAssignment | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\RosterAssignment.java | 10-42 |
| RosterStatusHistory | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\RosterStatusHistory.java | 9-29 |
| Schedule | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\Schedule.java | 12-39 |
| ShiftAssignment | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\ShiftAssignment.java | 11-52 |
| ShiftRequest | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\ShiftRequest.java | 12-45 |
| Staff | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\Staff.java | 10-61 |
| onCreate | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\Staff.java | 49-55 |
| onUpdate | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\Staff.java | 57-60 |
| User | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\User.java | 13-38 |
| WeeklyRoster | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\WeeklyRoster.java | 9-39 |

## Execution Flows

- **saveDraftRoster** (criticality: 0.79, depth: 3)
- **publishRoster** (criticality: 0.78, depth: 4)
- **createShift** (criticality: 0.73, depth: 3)
- **deleteShift** (criticality: 0.73, depth: 3)
- **createStaff** (criticality: 0.73, depth: 3)
- **updateStaff** (criticality: 0.72, depth: 3)
- **updateShift** (criticality: 0.72, depth: 3)
- **deactivateStaff** (criticality: 0.72, depth: 2)

## Dependencies

### Outgoing

- `Long` (23 edge(s))
- `String` (14 edge(s))
- `Instant` (8 edge(s))
- `LocalDateTime` (4 edge(s))
- `now` (3 edge(s))
- `LocalDate` (2 edge(s))
- `LocalTime` (2 edge(s))
- `UUID` (2 edge(s))
- `Boolean` (1 edge(s))

### Incoming

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java::StaffService.createStaff` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\AuditEvent.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuditService.java::AuditService.logShiftCreated` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuditService.java::AuditService.logShiftUpdated` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuditService.java::AuditService.logShiftDeleted` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuditService.java::AuditService.logRosterDraftSaved` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\AuditService.java::AuditService.logRosterPublished` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java::StaffService.updateStaff` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java::StaffService.deactivateStaff` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\FacilityUserScope.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\RoleMapping.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\RosterAssignment.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java::RosterService.saveAssignments` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\model\RosterStatusHistory.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java::RosterService.publishRoster` (1 edge(s))
