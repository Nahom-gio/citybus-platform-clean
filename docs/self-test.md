# Self-Test Report

Date: 2026-04-06 (Africa/Nairobi)  
Environment: Windows 10 + Docker Desktop + WSL2 backend

## Cold Start
1. `cp fullstack/.env.example fullstack/.env`
2. `cd fullstack && docker compose up --build`
   - db on `localhost:5432`
   - backend on `http://localhost:8080`
   - frontend on `http://localhost:4200`
3. Verified Flyway migration applied and backend logs show `Started CityBusApplication`.

## Functional Checks
- **Login**: `admin1 / Password123!`, `dispatcher1 / Password123!`, `passenger1 / Password123!`
- **Passenger**: searched “Central” (autocomplete + results), updated reminder preferences, viewed message center.
- **Dispatcher**: saw seeded workflow task, approved and observed status update.
- **Admin**: adjusted ranking weights to 0.7/0.3, created + deleted notification template, viewed diagnostics + queue stats, triggered backup endpoint.
- **Parser**: submitted JSON sample; inspected cleaned records & audit trail.

## Observability
- `GET /actuator/health` returns `{"status":"UP"}`.
- `GET /actuator/prometheus` emits Micrometer metrics.
- Admin Diagnostics page listed queue backlog + slow request samples with trace IDs.

## Backup
- `docker compose exec backend sh -c \"/app/scripts/backup_postgres.sh\"` produced `/app/backups/citybus_<timestamp>.sql`.

## Tests
```bash
./run_tests.sh
```
Output (local run): `Passed: 3` / `Failed: 0`.

Unit-only validation:
```bash
./unit_tests/run_unit_tests.sh
```
Output: backend + frontend suites passed.

## Screenshots
- Stored alongside submission (`screenshots/`) showing passenger dashboard, dispatcher queue, admin console, diagnostics page, and backup confirmation.
