# security-filter

## Overview

Directory-based community: backend/src/main/java/com/vis/security

- **Size**: 5 nodes
- **Cohesion**: 0.0964
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| JwtAuthenticationFilter | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\security\JwtAuthenticationFilter.java | 29-79 |
| doFilterInternal | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\security\JwtAuthenticationFilter.java | 39-78 |
| SecurityContextHelper | Class | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\security\SecurityContextHelper.java | 21-78 |
| extractUserUuidFromToken | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\security\SecurityContextHelper.java | 36-38 |
| extractUserIdFromToken | Function | E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\security\SecurityContextHelper.java | 75-77 |

## Execution Flows

- **getMyShiftRequests** (criticality: 0.88, depth: 2)
- **createShiftRequest** (criticality: 0.85, depth: 2)
- **getRosterByWeek** (criticality: 0.81, depth: 3)
- **saveDraftRoster** (criticality: 0.79, depth: 3)
- **getRosterStatus** (criticality: 0.78, depth: 3)
- **publishRoster** (criticality: 0.78, depth: 4)
- **listStaff** (criticality: 0.75, depth: 3)
- **getMySchedule** (criticality: 0.74, depth: 2)
- **createShift** (criticality: 0.73, depth: 3)
- **deleteShift** (criticality: 0.73, depth: 3)
- *... and 7 more flows.*

## Dependencies

### Outgoing

- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\exception\UnauthorizedException.java::UnauthorizedException` (4 edge(s))
- `warn` (3 edge(s))
- `UserRepository` (2 edge(s))
- `config:jwt.secret` (2 edge(s))
- `startsWith` (2 edge(s))
- `doFilter` (2 edge(s))
- `substring` (2 edge(s))
- `hmacShaKeyFor` (2 edge(s))
- `getBytes` (2 edge(s))
- `getBody` (2 edge(s))
- `parseClaimsJws` (2 edge(s))
- `build` (2 edge(s))
- `setSigningKey` (2 edge(s))
- `parserBuilder` (2 edge(s))
- `getSubject` (2 edge(s))

### Incoming

- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\security\JwtAuthenticationFilter.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\security\SecurityContextHelper.java` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ScheduleController.java::ScheduleController.getMySchedule` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java::ShiftController.createShift` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java::ShiftController.updateShift` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java::ShiftController.deleteShift` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java::ShiftController.listShifts` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftController.java::ShiftController.getShift` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java::ShiftRequestController.getMyShiftRequests` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java::ShiftRequestController.createShiftRequest` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java::StaffController.createStaff` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java::StaffController.listStaff` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java::StaffController.updateStaff` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\StaffController.java::StaffController.deactivateStaff` (1 edge(s))
- `E:\AAVA\testing\Salesloft-POC\backend\src\main\java\com\vis\controller\RosterController.java::RosterController.getRosterByWeek` (1 edge(s))
