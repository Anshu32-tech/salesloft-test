# repository-user

## Overview

Directory-based community: backend/src/main/java/com/vis/repository

- **Size**: 10 nodes
- **Cohesion**: 0.2500
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| FacilityUserScopeRepository | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\FacilityUserScopeRepository.java | 9-13 |
| findByUserId | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\FacilityUserScopeRepository.java | 12-12 |
| RoleMappingRepository | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\RoleMappingRepository.java | 9-13 |
| findByUserId | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\RoleMappingRepository.java | 12-12 |
| ScheduleRepository | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\ScheduleRepository.java | 9-12 |
| findByUserId | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\ScheduleRepository.java | 11-11 |
| ShiftRequestRepository | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\ShiftRequestRepository.java | 9-12 |
| findByUserId | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\ShiftRequestRepository.java | 11-11 |
| UserRepository | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\UserRepository.java | 9-13 |
| findByUsername | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\UserRepository.java | 12-12 |

## Execution Flows

- **getMyShiftRequests** (criticality: 0.88, depth: 2)
- **createShiftRequest** (criticality: 0.85, depth: 2)
- **login** (criticality: 0.81, depth: 3)
- **validateSession** (criticality: 0.80, depth: 2)
- **getMySchedule** (criticality: 0.74, depth: 2)

## Dependencies

### Incoming

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\service\SessionService.java::SessionService.validateSession` (3 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\service\AuthenticationService.java::AuthenticationService.authenticate` (2 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\FacilityUserScopeRepository.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\service\ShiftRequestService.java::ShiftRequestService.createShiftRequest` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\RoleMappingRepository.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\service\AuthorizationService.java::AuthorizationService.resolveAndValidateRole` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\ScheduleRepository.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\service\ScheduleService.java::ScheduleService.getScheduleForUser` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\ShiftRequestRepository.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\service\ShiftRequestService.java::ShiftRequestService.getShiftRequestsForUser` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\repository\UserRepository.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\security\SecurityContextHelper.java::SecurityContextHelper.extractUserIdFromToken` (1 edge(s))
