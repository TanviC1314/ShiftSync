# ShiftSync

Workforce management, shift tracking and business analytics for shift-based small and medium
businesses (retail, cafés, restaurants, hospitality).

ShiftSync has two connected experiences backed by one API and one database:

- **Staff** — a mobile-first PWA for viewing shifts, submitting availability, requesting swaps
  and leave, and clocking in/out.
- **Owner / Manager** — a web dashboard for managing the business, employees, scheduling,
  attendance, analytics and labour costs.

This repository is being built in large chunks, each pushed to `main` once it builds, tests and
runs end to end. See [`IMPLEMENTATION_CHECKLIST.md`](IMPLEMENTATION_CHECKLIST.md) for progress.

## Stack

| Layer      | Technology                                                             |
|------------|-------------------------------------------------------------------------|
| Frontend   | React 18, TypeScript, Vite, Tailwind CSS, React Router, PWA             |
| Backend    | Java 21, Spring Boot 3, Spring Security, Spring Data JPA, JWT           |
| Database   | PostgreSQL 16, Flyway migrations                                        |
| Testing    | JUnit 5, Mockito, AssertJ, Testcontainers, Vitest, React Testing Library|
| Infra      | Docker, Docker Compose, GitHub Actions                                  |

## Project layout

```
ShiftSync/
├── backend/   Spring Boot API (Java 21, Maven)
├── client/    React + TypeScript + Vite frontend
└── docker-compose.yml
```

## Running everything with Docker Compose

Requires Docker Desktop running.

```powershell
docker compose up --build
```

- Frontend: http://localhost:5173
- Backend API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html
- Postgres: localhost:5432 (user/password/db: `shiftsync`)

Set a real `JWT_SECRET` in a `.env` file at the repo root for anything beyond local development
(see `.env.example`).

## Running the backend locally (no Docker)

Requires Java 21 and a running PostgreSQL instance (or use `docker compose up postgres`).

```powershell
cd backend
./mvnw spring-boot:run
```

Environment variables (all have local-friendly defaults — see `backend/src/main/resources/application.yml`):

- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`
- `JWT_SECRET`, `JWT_ACCESS_TTL_MINUTES`, `JWT_REFRESH_TTL_DAYS`
- `CORS_ALLOWED_ORIGINS` (comma-separated)
- `SERVER_PORT`

### Backend tests

```powershell
cd backend
./mvnw clean test      # unit tests only (Mockito, no Docker required)
./mvnw clean verify    # unit + Testcontainers integration test (requires Docker running)
```

### Seeding demo data

`backend/src/main/resources/db/demo-seed.sql` is realistic demo data for exploring the app —
one business ("Riverside Cafe"), an owner/manager/three staff, locations/departments, shift
history (past and upcoming, one left unclocked so it shows up as a missed shift), a pending
leave request and a pending shift-swap request. It is a plain SQL script, not a Flyway
migration, so it's never applied automatically. Run it once against an already-migrated
database:

```powershell
cd backend
./mvnw spring-boot:run   # starts the app once, which runs the Flyway migrations, then Ctrl+C
psql -h localhost -p 5432 -U shiftsync -d shiftsync -f src/main/resources/db/demo-seed.sql
```

All seeded users share the password `Demo1234!` (e.g. `owner@demo.shiftsync.dev`,
`manager@demo.shiftsync.dev`, `alice@demo.shiftsync.dev`).

## Running the frontend locally (no Docker)

Requires Node.js 20+.

```powershell
cd client
copy .env.example .env   # point VITE_API_BASE_URL at your backend
npm install
npm run dev
```

### Frontend tests

```powershell
cd client
npm run test
npm run lint
npm run build
```

## What works today

- **Chunk 1 — Foundation & auth**: register a business and its owner account; JWT login with
  role-based access control (OWNER/MANAGER/STAFF); locations, departments and employees
  (with role, location, department and contracted weekly hours); every record scoped to the
  logged-in user's business, enforced server-side, never from client input.
- **Chunk 2 — Scheduling**: owners/managers create, assign, edit, publish and delete shifts;
  staff submit weekly availability and view their own schedule; server-side overlap,
  availability-conflict and minimum-rest-period rules.
- **Chunk 3 — Attendance, swaps & leave**: staff clock in/out (flagged late against the
  scheduled shift); staff request leave and shift swaps; owners/managers approve or reject
  both from one Approvals page.
- **Chunk 4 — Analytics**: an owner Insights page with a workforce overview, an attendance
  summary (sessions, lateness, hours worked) and labour cost by location, computed from
  completed attendance records and employee hourly rates, with CSV export.

See `IMPLEMENTATION_CHECKLIST.md` for exactly what's done vs. still open in each chunk.

## API documentation

Once the backend is running, interactive API docs are available at
`http://localhost:8080/swagger-ui.html`.
