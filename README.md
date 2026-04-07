# City Bus Operation & Service Coordination Platform

Dockerized Angular + Spring Boot system that powers passenger search/reminders, dispatcher workflows, admin configuration, data parsing/cleaning, internal notifications, and observability for city bus operations.

## Tech Stack
- Frontend: Angular 17, Angular Material, RxJS
- Backend: Spring Boot 3, Spring Security (JWT), Spring Data JPA, Flyway, Micrometer, Actuator
- Database: PostgreSQL 15
- Messaging/Scheduling: DB-backed queue + Spring Scheduling
- Containerization: Docker Compose (frontend, backend, postgres) using Node 18 and Java 17

## Getting Started
1. Copy `.env.example` to `.env` under `fullstack/` and adjust ports/secrets if needed.
2. From `fullstack/`, run `docker compose up --build`.
   - Frontend: http://localhost:4200
   - Backend API: http://localhost:8080
   - Postgres: localhost:5432
3. Seeded credentials:
   - Passenger: `passenger1 / Password123!`
   - Dispatcher: `dispatcher1 / Password123!`
   - Admin: `admin1 / Password123!`

> **Note**: If you've previously started the stack and later change Flyway migrations, run `docker compose down -v` first so Postgres is recreated with the updated schema.

The backend automatically runs Flyway migrations, seeds demo routes/stops/reservations, sets ranking weights, creates a workflow definition with pending tasks, and inserts a default notification template.

## Key Features
- **Passenger portal**: weighted search w/ autocomplete & pinyin matching, reminder preferences (lead time + DND), in-platform message center.
- **Secure auth**: JWT-based login with password policy (>= 8 chars), RBAC for passenger/dispatcher/admin, and Angular route guards + HTTP interceptor.
- **Dispatcher dashboard**: workflow task queue, approve/reject/return actions, escalation indicators, batch approvals.
- **Admin controls**: ranking weight tuning, notification template CRUD, field dictionaries, cleaning rules, diagnostics & queue stats, manual backup trigger.
- **Parsing pipeline**: JSON/HTML ingestion, persisted field mappings, normalization rules (area, price, dictionary replacements), audit log per rule application.
- **Notifications**: DB queue, scheduled reminder producer, queue consumer -> message center, rescheduling & retrying.
- **Observability**: trace IDs, structured slow-request logging, diagnostics table, Prometheus metrics, Actuator health.
- **Backup**: `fullstack/scripts/backup_postgres.sh` uses Compose env vars to run `pg_dump` into `/app/backups` (bind-mount recommended). Admin API can invoke it; README/design describe daily retention guidance.

## Tests
Run all suites (backend JUnit, Angular Karma, API pytest) via:

```bash
./run_tests.sh
```

Unit-only harness:

```bash
./unit_tests/run_unit_tests.sh
```

- Backend unit tests live in `fullstack/backend/src/test/java` and cover search ranking, reminders, workflow transitions, parser cleaning, desensitization, and auth helpers.
- Angular uses Karma/Jasmine (ChromeHeadless required).
- API contract tests (`API_tests/api_tests.py`) hit a running backend; ensure `docker compose up` is active or set `API_BASE_URL` before executing.

Both scripts handle the project’s nested directories with quotes so Windows paths like `New folder (19)` are supported.

## Verification Checklist
- `docker compose up --build` builds all services with no manual prep.
- Health endpoints: `GET /actuator/health`, `GET /actuator/prometheus`.
- Diagnostics UI: Admin → Diagnostics card.
- Backup run: `docker compose exec backend sh -c "/app/scripts/backup_postgres.sh"` or trigger via admin API; artifacts land in `/app/backups`.
- Sample workflow task visible under dispatcher login.
- API docs in `docs/api-spec.md`; design notes in `docs/design.md`.

## Backup Strategy
- Provided script `fullstack/scripts/backup_postgres.sh` uses env vars for credentials and writes timestamped dumps under `/app/backups` (mount to host for retention).
- Suggested retention: nightly cron (via host or lightweight sidecar) keeping ≥ 7 days; document actual policy in ops runbook.

## Additional Docs
- `docs/design.md`: module, workflow, queue, observability, and backup details.
- `docs/api-spec.md`: endpoint catalog with auth & error behaviors.
- `docs/self-test.md`: cold-start + verification checklist (attach screenshots alongside).
- `questions.md`: tracked business ambiguities, assumptions, and implemented resolutions.
