# API Specification

Base URL defaults to `http://localhost:8080`.

## Auth
- `POST /api/auth/login`
  - Body: `{ "username": "passenger1", "password": "Password123!" }`
  - 200 ? `{ "token": "..." }`
  - 400 if password length < 8 (policy check)
  - 401 on invalid credentials
- `GET /api/auth/me`
  - Header: `Authorization: Bearer <token>`
  - 200 ? `{ "id":1,"username":"passenger1","displayName":"Passenger One","roles":["PASSENGER"] }`

## Passenger (requires passenger/dispatcher/admin role)
- `POST /api/passenger/search`
  - Body: `{ "query": "Central" }`
  - 200 ? `[ { "stopId":1,"stopName":"Central Station","routeNumber":"101","score":0.73 }, ... ]`
- `GET /api/passenger/autocomplete?q=cen`
  - 200 ? `[ { "stopId":1,"suggestion":"Central Station" } ]`
- `GET /api/passenger/reminders`
  - 200 ? `[ { "routeId":1,"enabled":true,"leadMinutes":10,"dndStart":"22:00","dndEnd":"07:00" } ]`
- `PUT /api/passenger/reminders`
  - Body: `{"routeId":1,"enabled":true,"leadMinutes":5,"dndStart":"22:00","dndEnd":"07:00"}`
- `GET /api/passenger/messages`
- `POST /api/passenger/messages/{id}/read`

## Dispatcher / Workflow (dispatcher or admin role)
- `GET /api/workflows/tasks`
  - 200 ? `[ { "id":10,"instanceId":4,"nodeKey":"review","status":"PENDING","dueAt":"2024-04-06T18:00Z","escalated":false,"traceId":"..." } ]`
- `POST /api/workflows/tasks/{taskId}/actions`
  - Body: `{ "action": "APPROVE", "comment": "ok" }`
- `POST /api/workflows/tasks/batch`
  - Body: `{ "taskIds": [10,11], "action": "APPROVE" }`

## Imports / Parsing (dispatcher or admin)
- `POST /api/imports`
  - Body: `{ "sourceType":"JSON", "sourceVersion":"1", "parserVersion":"1", "mappingVersion":"1", "payload":"[...]", "fieldMapping": {"area":"area"} }`
  - 200 ? `<importId>`
- `GET /api/imports/{id}/records`
  - 200 ? `[ { "id":5, "rawPayload":"...", "cleanedPayload":"...", "status":"CLEANED" } ]`

## Admin
- `PUT /api/admin/settings/ranking-weights` body `{ "frequencyWeight":0.6, "popularityWeight":0.4 }`
- `GET/POST/PUT/DELETE /api/admin/templates`
- `GET/POST/PUT/DELETE /api/admin/dictionaries`
- `GET/POST/PUT/DELETE /api/admin/cleaning-rules`
- `GET /api/admin/diagnostics/alerts`
- `GET /api/admin/diagnostics/queue`
- `POST /api/admin/backups/trigger`
  - Runs local `backup_postgres.sh` and returns stdout string

## Diagnostics / Health
- `GET /actuator/health`
- `GET /actuator/prometheus`

## Error Format
- 400 validation ? `{ "code":400,"msg":"Invalid request" }`
- 401 ? Spring default with no stack trace
- 403 ? returned for insufficient role/ownership (e.g., marking another user’s notification)

## Security Notes
- JWT tokens required for all non-auth endpoints.
- Passwords must be =8 characters; credentials stored with BCrypt hashing.
- Diagnostics responses include `X-Trace-Id` header for correlation.
