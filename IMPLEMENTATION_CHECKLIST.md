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

## Chunk 2 — Shift scheduling & availability — not started
- [ ] Staff: submit weekly availability, view weekly/monthly calendar, shift details, notifications
- [ ] Owner: create/edit/delete shifts, weekly rotas, publish schedules, staffing requirements
- [ ] Scheduling rules: overlap detection, availability conflicts, max hours, min rest, understaffing warnings

## Chunk 3 — Attendance, shift swaps & leave — not started
- [ ] Clock in/out, scheduled vs actual hours, late/early/missed detection, correction requests
- [ ] Shift swap requests, cover offers, manager approval
- [ ] Leave requests and approval, leave history
- [ ] Notifications for all of the above

## Chunk 4 — Owner analytics, reports & complete prototype — not started
- [ ] Workforce overview, shift analytics, attendance analytics
- [ ] Labour cost analytics (hourly rates already captured on `employees`/`employee_contracts`)
- [ ] CSV/PDF exports
- [ ] Seeded realistic demo data

## Phase 2 — small daily improvements — not started
Smart scheduling, advanced analytics, employee experience polish, owner experience polish,
product quality (accessibility, performance, monitoring).
