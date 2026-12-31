# ShiftSync Implementation Checklist

## Chunk 1 — Foundation, authentication & business management — ✅ done

Backend
- [x] Spring Boot 3 / Java 21 project, PostgreSQL, Flyway migrations
- [x] `businesses`, `locations`, `departments`, `roles`, `users`, `employees`, `employee_contracts` schema
- [x] JWT authentication (register business + owner, login)
- [x] Role-based access control (OWNER, MANAGER, STAFF) via Spring Security method security
- [x] Business, location and department management APIs
- [x] Employee creation (account + profile + contract hours in one step) and management APIs
- [x] Centralized validation and error handling (`GlobalExceptionHandler`)
- [x] Multi-tenant isolation enforced server-side from the JWT, never from client-supplied IDs
- [x] OpenAPI / Swagger UI
- [x] Unit tests (JUnit 5 + Mockito) for auth and employee services
- [x] Testcontainers integration test covering register → login → locations → departments →
      employees → role-based access (runs in CI; requires Docker locally)

Frontend
- [x] React + TypeScript + Vite + Tailwind CSS
- [x] Login and business registration pages
- [x] Role-specific layouts/navigation (owner/manager web layout, staff mobile layout)
- [x] Owner dashboard, employees, locations and departments pages (full CRUD for
      locations/departments, create for employees)
- [x] Staff dashboard and profile page
- [x] Reusable UI components (Button, Input, Select, Card, Badge, Modal, Alert, EmptyState, Spinner)
- [x] Loading, error and empty states throughout
- [x] Vitest + React Testing Library tests

Infra
- [x] Dockerfiles for backend and frontend
- [x] docker-compose.yml (Postgres + backend + frontend)
- [x] GitHub Actions CI (backend build+test, frontend lint+test+build)
- [x] README with local and Docker run instructions

## Chunk 2 — Shift scheduling & availability — in progress
- [x] Staff: submit/edit weekly availability (per day: hours or marked unavailable)
- [x] Staff: view assigned shifts (own schedule, status DRAFT/PUBLISHED)
- [x] Owner: create/edit/delete shifts, assign an employee, publish a shift
- [x] Scheduling rules enforced server-side: overlap detection, availability conflicts
      (assigning a shift on a day the employee marked unavailable), minimum rest period
      between shifts (from the employee's contract)
- [ ] Weekly/monthly calendar view (currently a flat list)
- [ ] Weekly rotas as a batch concept (shifts are created/published individually)
- [ ] Staffing requirements per shift/role, understaffing warnings
- [ ] Notifications (shift assigned/changed, schedule published)

## Chunk 3 — Attendance, shift swaps & leave — in progress
- [x] Clock in/out (one active session per employee), late detection against the scheduled shift
- [x] Shift swap requests (hand off a shift, optionally to a named colleague), manager approval
      reassigns the shift
- [x] Leave requests and approval/rejection workflow
- [x] Owner "Approvals" page (leave, swaps, recent attendance); staff "Requests" page
- [x] Missed-shift detection (a published, assigned shift with no attendance record once it has
      started), surfaced to owners/managers on the Approvals page
- [x] In-app notifications: shift published, leave/swap approved or rejected — bell with unread
      count on both the owner and staff layouts
- [ ] Early-arrival / correction requests
- [ ] Cover offers to multiple colleagues at once (currently a single named target or open)

## Chunk 4 — Owner analytics, reports & complete prototype — in progress
- [x] Workforce overview (active employees, locations, departments, upcoming published shifts,
      pending leave/swap requests)
- [x] Attendance analytics (sessions, completed, late count, total hours worked over a rolling window)
- [x] Labour cost analytics by location, from completed attendance records × employee hourly rate
- [x] Owner "Insights" page surfacing all of the above
- [x] CSV export for labour cost
- [x] Seeded realistic demo data (`backend/src/main/resources/db/demo-seed.sql`; see README
      "Seeding demo data")
- [ ] PDF exports

## Phase 2 — small daily improvements — not started
Smart scheduling, advanced analytics, employee experience polish, owner experience polish,
product quality (accessibility, performance, monitoring).
