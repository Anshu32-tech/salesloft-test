# security-security-context-helper

## Overview

Directory-based community: backend/src/main/java/com/vis/security

- **Size**: 2 nodes
- **Cohesion**: 0.0357
- **Dominant Language**: java

## Members

| Name | Kind | File | Lines |
|------|------|------|-------|
| SecurityContextHelper | Class | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\security\SecurityContextHelper.java | 20-64 |
| extractUserIdFromToken | Function | C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\security\SecurityContextHelper.java | 30-63 |

## Execution Flows

- **getMyShiftRequests** (criticality: 0.88, depth: 2)
- **createShiftRequest** (criticality: 0.85, depth: 2)
- **getMySchedule** (criticality: 0.74, depth: 2)

## Dependencies

### Outgoing

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\exception\UnauthorizedException.java::UnauthorizedException` (4 edge(s))
- `warn` (3 edge(s))
- `UserRepository` (1 edge(s))
- `config:jwt.secret` (1 edge(s))
- `startsWith` (1 edge(s))
- `substring` (1 edge(s))
- `hmacShaKeyFor` (1 edge(s))
- `getBytes` (1 edge(s))
- `getBody` (1 edge(s))
- `parseClaimsJws` (1 edge(s))
- `build` (1 edge(s))
- `setSigningKey` (1 edge(s))
- `parserBuilder` (1 edge(s))
- `getSubject` (1 edge(s))
- `orElseThrow` (1 edge(s))

### Incoming

- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\security\SecurityContextHelper.java` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\controller\ScheduleController.java::ScheduleController.getMySchedule` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java::ShiftRequestController.getMyShiftRequests` (1 edge(s))
- `C:\Users\akshaya.girniwale\OneDrive - ascendion\Documents\Vista_POC\backend\src\main\java\com\vis\controller\ShiftRequestController.java::ShiftRequestController.createShiftRequest` (1 edge(s))
