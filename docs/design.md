# City Bus Platform Design

## Architecture Overview
- **Backend**: Spring Boot 3 service exposing REST APIs, JWT auth, RBAC, Flyway-managed PostgreSQL schema, scheduled jobs, message queue workers, and observability (Actuator, Micrometer, diagnostics tables, structured logging with trace IDs).
- **Frontend**: Angular 17 SPA with Angular Material, role-aware routing, feature dashboards for passenger/dispatcher/admin, typed API clients, and HTTP interceptor for JWT.
- **Database**: PostgreSQL hosting operational tables (users, routes, stops, workflows, parsing artifacts, queue, diagnostics) with Flyway migrations for reproducibility.
- **Messaging**: Database-backed `message_queue` table plus scheduler-driven producers/consumers for reminders, escalations, and message center delivery.
- **Containerization**: Docker Compose orchestrates Postgres, backend, and frontend, wiring env vars via `.env` for one-command startup.
- **Security**: JWT auth with BCrypt-hashed credentials, password policy validation (≥8 characters) before authentication, and role-based access control per passenger/dispatcher/admin scopes.

## Module Boundaries
- `controller`: Request validation, mapping to DTOs, HTTP status decisions only.
- `service`: Business logic (search weighting, reminder state, workflow advancement, parsing, queue processing, diagnostics, backup invocation).
- `repository`: Spring Data JPA for persistence per aggregate.
- `workflow`, `parser`, `queue`, `monitoring`, `scheduler`: Domain-specific packages for clarity and to keep concerns isolated.
- Angular `features/*`: Role UIs built atop shared services/models.

## Entities Summary
Key tables/entities: users/roles/user_roles, bus_routes/stops/stop_search_index, system_settings, reminder_preferences, reservations, notifications, message_queue, notification_templates, workflow_definitions/nodes/instances/tasks/actions/escalations, cleaning_rules, field_dictionaries, source_imports, parsed_records, parsed_record_audit, audit_logs, diagnostics_reports.

## Workflow Engine Design
- Definitions and nodes describe routes with JSON config (assignee role, SLA hours, branching `next`).
- Instances track status + trace IDs.
- Tasks represent actionable steps with due dates; scheduler escalates >24h tasks, enqueuing internal alerts.
- Controllers expose task lists, single actions, batch operations.

## Parsing & Cleaning Pipeline
- `ImportController` accepts JSON/HTML payloads plus field mappings.
- `ParserService` persists `SourceImport`, splits payload into records, applies mapping, executes cleaning rules (`NORMALIZE_AREA`, `NORMALIZE_PRICE`, `DICT_REPLACE`), logs per-rule audits, and stores both raw and cleaned JSON for traceability.

## Queue Design
- Simple DB queue with exponential retries + max retry cap, statuses (pending/processing/completed/failed).
- `ReminderScheduler` enqueues due reminders respecting lead time + DND windows.
- `QueueProcessingScheduler` dequeues and dispatches to notification service.
- Diagnostics track backlog; admin UI surfaces counts.

## Observability
- Trace IDs injected via filter, propagated to logs + response header.
- Request timing filter writes slow calls (>500ms) to diagnostics table.
- Micrometer w/ Prometheus endpoint plus Actuator health.
- Diagnostics scheduler creates backlog alerts for admin view.

## Backup Strategy
- `scripts/backup_postgres.sh` runs `pg_dump` using Compose env vars, writing to `/app/backups` (bind-mount friendly).
- `BackupService` optionally triggers script via admin API.
- README documents manual + cron-based usage recommendations.

## Assumptions & Tradeoffs
- Single Postgres instance satisfies queue + ORM; no external brokers.
- HTML parsing simplified to templated payload capture for brevity.
- Workflow branching uses JSON metadata for light conditional handling; complex BPMN out of scope but can extend nodes/configs.
- API tests require running stack; `run_tests.sh` coordinates backend/frontend/unit/API coverage.
