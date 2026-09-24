# service-service

## Overview

Directory-based community: backend/src/main/java/com/vis/service

- **Size**: 22 nodes
- **Cohesion**: 0.0527
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| AuthenticationService | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\AuthenticationService.java | 29-98 |
| authenticate | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\AuthenticationService.java | 45-97 |
| AuthorizationService | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\AuthorizationService.java | 14-73 |
| resolveAndValidateRole | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\AuthorizationService.java | 33-52 |
| validateRoleForEndpoint | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\AuthorizationService.java | 54-72 |
| ScheduleService | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ScheduleService.java | 15-50 |
| getScheduleForUser | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ScheduleService.java | 22-38 |
| mapToDto | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ScheduleService.java | 40-49 |
| SessionService | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\SessionService.java | 31-143 |
| logout | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\SessionService.java | 46-78 |
| validateSession | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\SessionService.java | 80-142 |
| ShiftRequestService | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftRequestService.java | 19-82 |
| getShiftRequestsForUser | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftRequestService.java | 27-43 |
| createShiftRequest | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftRequestService.java | 45-69 |
| mapToDto | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftRequestService.java | 71-81 |
| StaffService | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java | 29-261 |
| createStaff | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java | 38-80 |
| listStaff | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java | 82-117 |
| updateStaff | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java | 119-182 |
| deactivateStaff | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java | 184-242 |
| mapToStaffResponse | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java | 244-256 |
| isSchedulingEligible | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java | 258-260 |

## Execution Flows

- **getMyShiftRequests** (criticality: 0.88, depth: 2)
- **createShiftRequest** (criticality: 0.85, depth: 2)
- **login** (criticality: 0.81, depth: 3)
- **validateSession** (criticality: 0.80, depth: 2)
- **logout** (criticality: 0.77, depth: 2)
- **listStaff** (criticality: 0.74, depth: 3)
- **getMySchedule** (criticality: 0.74, depth: 2)
- **createStaff** (criticality: 0.73, depth: 3)
- **updateStaff** (criticality: 0.72, depth: 3)
- **deactivateStaff** (criticality: 0.72, depth: 2)
- *... and 1 more flows.*

## Dependencies

### Outgoing

- `warn` (19 edge(s))
- `info` (15 edge(s))
- `build` (15 edge(s))
- `orElseThrow` (11 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\model\User.java::User.getId` (9 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\model\Staff.java::Staff.getId` (9 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\model\RoleMapping.java::RoleMapping.getRole` (8 edge(s))
- `stream` (8 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\exception\UnauthorizedException.java::UnauthorizedException` (8 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\repository\FacilityUserScopeRepository.java::FacilityUserScopeRepository.findByUserId` (7 edge(s))
- `debug` (7 edge(s))
- `toString` (7 edge(s))
- `facilityId` (6 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\model\FacilityUserScope.java::FacilityUserScope.getFacilityId` (6 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\exception\ForbiddenException.java::ForbiddenException` (6 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\AuthenticationService.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\AuthController.java::AuthController.login` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\AuthorizationService.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ScheduleService.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ScheduleController.java::ScheduleController.getMySchedule` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\SessionService.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java::SessionController.logout` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\SessionController.java::SessionController.validateSession` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\ShiftRequestService.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java::ShiftRequestController.createShiftRequest` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java::ShiftRequestController.getMyShiftRequests` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\service\StaffService.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java::StaffController.createStaff` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java::StaffController.deactivateStaff` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java::StaffController.listStaff` (1 edge(s))
