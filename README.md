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

## Chunk 1 — what works today

- Register a new business and its owner account.
- Log in as owner, manager or staff with JWT-based authentication and role-based access control.
- Owners/managers can create locations and departments.
- Owners/managers can add employees, assign them OWNER/MANAGER/STAFF roles, a location, a
  department and contracted weekly hours.
- Staff can log in and see their own profile; they cannot see other employees' data
  (enforced server-side via the authenticated user's business and role, never from client input).
- Every record is scoped to the business the logged-in user belongs to — multi-tenant isolation
  is enforced in the service layer, not just the UI.

Shift scheduling, attendance tracking, shift swaps/leave and analytics are **not** built yet —
see `IMPLEMENTATION_CHECKLIST.md` for what's next (Chunks 2–4).

## API documentation

Once the backend is running, interactive API docs are available at
`http://localhost:8080/swagger-ui.html`.
