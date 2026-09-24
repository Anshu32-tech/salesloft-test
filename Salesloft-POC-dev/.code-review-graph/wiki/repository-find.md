# repository-find

## Overview

Directory-based community: backend/src/main/java/com/vis/repository

- **Size**: 28 nodes
- **Cohesion**: 0.2833
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AuditEventRepository | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\AuditEventRepository.java | 9-11 |
| FacilityUserScopeRepository | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\FacilityUserScopeRepository.java | 9-13 |
| findByUserId | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\FacilityUserScopeRepository.java | 12-12 |
| RoleMappingRepository | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\RoleMappingRepository.java | 9-13 |
| findByUserId | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\RoleMappingRepository.java | 12-12 |
| RosterAssignmentRepository | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\RosterAssignmentRepository.java | 14-32 |
| findByRosterId | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\RosterAssignmentRepository.java | 17-17 |
| findOverlappingAssignments | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\RosterAssignmentRepository.java | 19-27 |
| deleteByRosterId | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\RosterAssignmentRepository.java | 29-31 |
| RosterRepository | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\RosterRepository.java | 11-17 |
| findByWeekIdentifierAndFacilityId | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\RosterRepository.java | 14-14 |
| findByFacilityIdAndStatus | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\RosterRepository.java | 16-16 |
| RosterStatusHistoryRepository | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\RosterStatusHistoryRepository.java | 10-14 |
| findByRosterIdOrderByChangedAtDesc | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\RosterStatusHistoryRepository.java | 13-13 |
| ScheduleRepository | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\ScheduleRepository.java | 9-12 |
| findByUserId | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\ScheduleRepository.java | 11-11 |
| ShiftRepository | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\ShiftRepository.java | 13-35 |
| findByFacilityIdAndStartTimeBetween | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\ShiftRepository.java | 16-20 |
| findByStaffIdAndStartTimeLessThanAndEndTimeGreaterThan | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\ShiftRepository.java | 22-28 |
| findByStaffIdAndStartTimeBetween | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\ShiftRepository.java | 30-34 |
| ShiftRequestRepository | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\ShiftRequestRepository.java | 9-12 |
| findByUserId | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\ShiftRequestRepository.java | 11-11 |
| StaffRepository | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\StaffRepository.java | 12-28 |
| findByFacilityId | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\StaffRepository.java | 15-15 |
| findByFacilityIdAndId | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\StaffRepository.java | 17-17 |
| findByFacilityIdWithFilters | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\StaffRepository.java | 19-27 |
| UserRepository | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\UserRepository.java | 9-13 |
| findByUsername | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\UserRepository.java | 12-12 |

## Execution Flows

- **getMyShiftRequests** (criticality: 0.88, depth: 2)
- **createShiftRequest** (criticality: 0.85, depth: 2)
- **login** (criticality: 0.81, depth: 3)
- **getRosterByWeek** (criticality: 0.81, depth: 3)
- **validateSession** (criticality: 0.80, depth: 2)
- **saveDraftRoster** (criticality: 0.79, depth: 3)
- **getRosterStatus** (criticality: 0.78, depth: 3)
- **publishRoster** (criticality: 0.78, depth: 4)
- **listStaff** (criticality: 0.75, depth: 3)
- **getMySchedule** (criticality: 0.74, depth: 2)
- *... and 9 more flows.*

## Dependencies

### Incoming

- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\SessionService.java::SessionService.validateSession` (3 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\AuthenticationService.java::AuthenticationService.authenticate` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftService.java::ShiftService.createShift` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftService.java::ShiftService.updateShift` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftService.java::ShiftService.listShifts` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java::StaffService.listStaff` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java::StaffService.updateStaff` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java::StaffService.deactivateStaff` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\security\JwtAuthenticationFilter.java::JwtAuthenticationFilter.doFilterInternal` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\RosterService.java::RosterService.getRosterByWeek` (2 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\AuditEventRepository.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\FacilityUserScopeRepository.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftRequestService.java::ShiftRequestService.createShiftRequest` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftService.java::ShiftService.deleteShift` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftService.java::ShiftService.getShift` (1 edge(s))
