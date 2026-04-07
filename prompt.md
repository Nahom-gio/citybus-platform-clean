You are building a submission-grade full-stack repository for a strict QA review process.

Follow these rules throughout:
- Build a COMPLETE runnable engineering project, not snippets.
- Use Angular for the frontend, Spring Boot for the backend, and PostgreSQL for the database.
- For this full-stack project, `docker compose up` must bring up the full system with no manual setup.
- Use clean layered architecture.
- Include truthful README, docs, tests, and packaging artifacts.
- Do not fake any core requirement.
- Prefer minimal but real implementations over overengineering.

PROJECT GOAL  
Build a “City Bus Operation and Service Coordination Platform” for three roles:
1. passengers  
2. dispatchers  
3. operation administrators

TECH STACK

Frontend:
- Angular
- Angular Router
- Angular Material or another mainstream Angular UI library
- RxJS
- typed service layer for API calls

Backend:
- Java Spring Boot
- Spring Web
- Spring Security
- Spring Data JPA
- Spring Validation
- Spring Scheduling
- Actuator
- Micrometer or equivalent local metrics support
- Flyway or Liquibase for database migrations

Database:
- PostgreSQL

Containerization:
- Dockerfile(s)
- docker-compose.yml
- all services defined explicitly
- explicit port exposure
- no host machine assumptions
- no private services
- no external SMS/email/push services

DELIVERY REQUIREMENTS  
Produce a complete repo that includes:
- repo/ project code
- docs/design.md
- docs/api-spec.md
- questions.md
- README.md
- .env.example
- unit_tests/
- API_tests/
- run_tests.sh

If you create additional helpful docs, keep them inside docs/.

ARCHITECTURE REQUIREMENTS  

Backend structure should be layered like:
- src/main/java/.../controller
- src/main/java/.../service
- src/main/java/.../repository
- src/main/java/.../domain or entity
- src/main/java/.../dto
- src/main/java/.../config
- src/main/java/.../scheduler
- src/main/java/.../workflow
- src/main/java/.../queue
- src/main/java/.../parser
- src/main/java/.../audit
- src/main/java/.../monitoring
- src/main/java/.../security

Frontend structure should be clear like:
- src/app/core
- src/app/shared
- src/app/features/passenger
- src/app/features/dispatcher
- src/app/features/admin
- src/app/layout
- src/app/models
- src/app/services

Never mix controller logic, database access, and business rules in one file.

IMPLEMENT ALL CORE FEATURES BELOW

==================================================  
1. PASSENGER FEATURES  
==================================================

Build an English-language passenger interface in Angular.

1.1 Route and stop search  
Passengers must be able to search bus routes and stops by:
- route number
- stop name
- keywords

Search must support:
- autocomplete suggestions
- pinyin matching
- initial-letter matching
- deduplicated results
- sorting by “frequency priority + stop popularity”

Implement this in a real way:
- add searchable fields for stops/routes such as:
  - display_name
  - normalized_name
  - keyword_aliases
  - pinyin_full
  - pinyin_initials
- implement weighted ranking logic
- allow admin-configurable ranking weights
- deduplicate records before returning results

1.2 Search ranking  
Because the prompt does not provide an exact formula, implement a configurable weighted score:
- default frequency weight = 0.6
- default popularity weight = 0.4

Store these weights in admin-managed settings so ranking behavior is not hardcoded.

1.3 Reminder preferences  
On the search results or reminder settings area, users can configure arrival reminder preferences:
- notification enabled/disabled toggle
- reminder lead time default 10 minutes before arrival/start time
- do-not-disturb period, e.g. 22:00–07:00
- user-specific reminder settings

1.4 Message center  
Passengers must have a centralized message center showing in-platform notifications for:
- successful reservations
- upcoming reminders
- missed check-ins (5 minutes after start time)
- other relevant local system messages

Message center requirements:
- list view
- unread/read status
- category/type
- created time
- desensitized content if sensitivity level requires it

==================================================  
2. DISPATCHER FEATURES  
==================================================  

Build a dispatcher dashboard to process tasks including:
- route data change approvals
- reminder rule configurations
- abnormal data reviews

2.1 Workflow engine requirements  
Implement a lightweight but real workflow engine that supports:
- conditional branching
- joint/parallel approvals
- task return for resubmission
- timeout escalation if task remains unprocessed for 24 hours
- visual progress tracking
- batch processing actions

Do not fake this with static statuses only. Build a minimal but real model with:
- workflow definitions
- workflow nodes/steps
- workflow instances
- task assignments
- task actions
- escalation rules
- audit history

2.2 Workflow UI  
Dispatcher dashboard should include:
- task list
- filters by status/type/priority
- task detail view
- progress visualization
- action buttons:
  - approve
  - reject
  - return for resubmission
  - batch approve where allowed
- escalation indication

==================================================  
3. ADMIN FEATURES  
==================================================

Administrators manage:
- notification templates
- sorting rule weights
- field standard dictionaries

3.1 Notification templates  
Allow CRUD for local message templates used by the message center / notification system.

3.2 Search ranking weights  
Allow admin to configure weights used in search ranking.

3.3 Standard dictionaries  
Allow admin to maintain field standard dictionaries used in parsing and cleaning, such as:
- stop name rules
- address normalization references
- apartment/residential area labels
- area unit normalization rules
- price normalization rules

==================================================  
4. BUS DATA INTEGRATION / PARSING / CLEANING  
==================================================

This is a core requirement. Implement real parsing and cleaning.

4.1 Input types  
Support structured parsing of:
- HTML templates
- JSON templates

Allow uploaded or imported local sample files/templates.

4.2 Field mapping  
Implement configurable or at least persisted field mapping for source-to-target fields.

Target fields may include:
- stop names
- addresses
- residential area names
- apartment types
- areas
- prices

4.3 Version management  
Track changes in stop structures and parsing schemas with version management:
- imported source version
- parser version
- field mapping version
- change history

4.4 Cleaning and standardization  
Implement configurable cleaning rules and audit logging.

Examples:
- areas normalized to ㎡
- prices normalized to yuan/month
- missing fields stored as NULL
- source logging retained for missing/invalid fields

For each imported record, retain:
- original source values
- cleaned values
- rule applications
- source file/template reference
- import timestamp
- who imported it if applicable

4.5 Audit logs  
Retain audit logs for:
- parsing imports
- cleaning rule changes
- admin updates
- workflow actions

==================================================  
5. AUTHENTICATION / SECURITY  
==================================================

Authentication is local only:
- username + password login
- no SSO
- no external auth provider

Requirements:
- password minimum 8 characters
- salted password hashing
- role-based access control for passenger / dispatcher / admin
- secure session or token-based auth
- route guards on frontend
- proper authorization checks on backend

Never store plaintext passwords.  
Never expose secrets in frontend.

==================================================  
6. NOTIFICATION / INTERNAL MESSAGE QUEUE  
==================================================

Notifications must not rely on external SMS/email/push providers.

Implement a local in-platform notification queue.

Recommended approach:
- database-backed message queue table
- scheduler job for due reminder creation
- queue consumer service
- retries/failure status
- delivered messages written to message center

Events to support:
- reservation success
- reminder due
- missed check-in
- workflow timeout escalation
- system/local alerts where relevant

==================================================  
7. OBSERVABILITY / MONITORING  
==================================================

Implement observability features in a real but minimal way.

Requirements:
- structured logging
- metrics
- health checks
- trace IDs across key workflows

Track trace IDs at least for:
- search requests
- parsing/import flows
- workflow processing
- queue consumption

Implement local diagnostics for:
- queue backlog threshold alerts
- API P95 response times exceeding 500ms

Since this is offline/local, alerts can be:
- persisted in a diagnostics table
- shown in an admin diagnostics screen
- written to structured logs

Include:
- health endpoint
- metrics endpoint or equivalent local metrics view
- diagnostic report generation

==================================================  
8. LOCAL BACKUP STRATEGY  
==================================================

Because the prompt requires local backup strategy, implement a simple documented local backup mechanism.

Minimal acceptable implementation:
- a documented PostgreSQL backup script
- optional scheduled backup container/job
- retention policy documented in README/design.md

Do not overengineer. Keep it local and reproducible.

==================================================  
9. DATABASE DESIGN  
==================================================

Design a reasonable schema. Suggested tables include:
- users
- roles
- user_roles
- bus_routes
- bus_stops
- stop_search_index
- reminder_preferences
- reservations
- notifications
- message_queue
- notification_templates
- workflow_definitions
- workflow_nodes
- workflow_instances
- workflow_tasks
- workflow_actions
- workflow_escalations
- cleaning_rules
- field_dictionaries
- source_imports
- source_import_versions
- parsed_records
- parsed_record_audit
- audit_logs
- diagnostics_reports
- system_settings

You may refine names, but preserve the required behavior.

==================================================  
10. API DESIGN  
==================================================

Create RESTful APIs for:
- auth
- passenger search
- autocomplete
- reminder settings
- message center
- dispatcher task dashboard
- workflow actions
- admin settings
- notification templates
- standard dictionaries
- data import/parsing
- cleaning rules
- diagnostics
- health/metrics summary if needed

All APIs must:
- validate request body/query/path params
- return proper HTTP status codes
- return structured JSON errors such as:
  `{"code":400,"msg":"Invalid request"}`

Do not return raw stack traces.

==================================================  
11. FRONTEND REQUIREMENTS  
==================================================

Passenger UI:
- search bar with autocomplete
- search results list/table/cards
- reminder preference controls
- message center

Dispatcher UI:
- task dashboard
- filters
- detail panel
- progress visualization
- batch actions

Admin UI:
- notification template management
- ranking weights configuration
- field dictionary management
- diagnostics page
- cleaning rule management

General UI:
- responsive enough for desktop use
- loading states
- empty states
- error states
- no dead links
- clear navigation
- mainstream UI look, not raw unstyled HTML

==================================================  
12. TESTING REQUIREMENTS  
==================================================

You MUST generate:
- unit_tests/
- API_tests/
- run_tests.sh

12.1 Unit tests should cover:
- search ranking logic
- deduplication logic
- pinyin/initial matching helpers
- reminder scheduling logic
- do-not-disturb suppression logic
- workflow state transitions
- escalation logic
- parsing and cleaning rules
- desensitization rules
- auth validation and password policy

12.2 API tests should cover:
- login success/failure
- search endpoints with valid and invalid params
- reminder settings update
- message center retrieval
- workflow actions and authorization
- admin CRUD endpoints
- parsing/import endpoints
- diagnostics endpoints
- permission errors
- missing parameter cases

12.3 run_tests.sh  
Provide one script that runs all tests and outputs a clear summary with pass/fail counts.

==================================================  
13. QUESTIONS.MD  
==================================================

Create questions.md and record ambiguities using this exact format:

Question:  
<unclear area>

Assumption:  
<your interpretation>

Solution:  
<how you implemented it>

Include at minimum these ambiguities:
1. exact search ranking formula
2. pinyin matching scope in an English interface
3. workflow branching rule semantics
4. local alert delivery channel
5. local backup schedule/retention policy

==================================================  
14. DOCS  
==================================================

Create:
- docs/design.md
- docs/api-spec.md

design.md should include:
- architecture overview
- module boundaries
- entity summary
- workflow engine design
- parsing/cleaning pipeline
- queue design
- observability approach
- backup strategy
- assumptions and tradeoffs

api-spec.md should include:
- endpoints
- methods
- request/response examples
- auth requirements
- error cases

==================================================  
15. README  
==================================================

README must be truthful and include:
- project overview
- architecture summary
- exact startup steps
- exact ports
- default local credentials if seeded
- how to run tests
- how to import sample data
- how to verify key workflows
- health/metrics/diagnostics locations
- backup strategy instructions

Do not invent commands or ports.  
Everything must match the actual repo.

==================================================  
16. DOCKER / STARTUP  
==================================================

`docker compose up` must start the full system.

Include:
- frontend service
- backend service
- postgres service
- optional backup/scheduler helper only if truly needed

Use:
- explicit port mappings
- startup dependency handling
- environment variables through .env.example
- seeded local data if helpful for demo/testing

Ensure the project runs in a clean environment without local manual installs.

==================================================  
17. IMPLEMENTATION PRIORITY  
==================================================

Work in this order:
1. architecture and folder structure
2. database schema and migrations
3. backend core modules
4. auth and RBAC
5. search and ranking
6. workflow engine
7. parser/cleaning pipeline
8. queue and scheduled notifications
9. observability and diagnostics
10. Angular UI
11. tests
12. docs
13. README
14. final cleanup

==================================================  
18. IMPORTANT CONSTRAINTS  
==================================================

Do NOT:
- use external SMS/email/push services
- use private APIs
- make the queue fake
- make the workflow fake
- hardcode successful login
- hardcode search results
- ignore pinyin/initial matching
- ignore audit logging
- ignore health/metrics/diagnostics
- skip questions.md
- skip tests

Prefer a minimal truthful implementation over a huge incomplete one.

==================================================  
19. FIRST OUTPUT REQUIRED  
==================================================

Before writing code, first produce:
1. a concise architecture plan
2. the final folder structure
3. the main entities/tables
4. the main API modules
5. the biggest risks/ambiguities
6. the implementation plan in phases

Then begin implementation.

==================================================  
20. FINAL QUALITY BAR  
==================================================

This repository should look like a real senior-engineered QA-safe submission:
- layered
- testable
- documented
- reproducible
- containerized
- maintainable
- truthful to the prompt
