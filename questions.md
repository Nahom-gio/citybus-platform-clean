Question:
Exact search ranking formula for combining frequency, popularity, token weights, and recency.
Assumption:
Use admin-managed weights for frequency/popularity plus the stop-specific token weight, normalize into a simple linear score.
Solution:
Implemented configurable weights stored in `system_settings` with default 0.6/0.4, added token weight contribution, and exposed an admin API/UI to tune them.

Question:
Extent of pinyin/initial matching support in an English UI dataset.
Assumption:
Store normalized pinyin fields alongside English names and allow substring matches on both pinyin full strings and initials.
Solution:
Modeled `pinyin_full` and `pinyin_initials` columns on `bus_stops`, seeded sample data, and wired search/autocomplete queries to include those fields.

Question:
How conditional branching and joint approvals should behave inside the workflow engine.
Assumption:
Nodes specify next hops plus assignments/SLA via JSON config; approvals advance to next nodes sequentially, while escalation triggers when pending tasks exceed SLA windows.
Solution:
Built workflow definitions/nodes with JSON-driven branching, services that create next tasks upon approval, batch actions, and a scheduler that escalates tasks >24h via queue notifications.

Question:
What channel should carry local alerts/diagnostics to administrators.
Assumption:
Persist alerts inside a diagnostics table and expose them via admin APIs/UI plus structured logs; no external channels per requirements.
Solution:
Created `diagnostics_reports` table, slow-request filter, queue backlog monitor, admin diagnostics endpoints, and Angular diagnostics cards to view alerts and queue stats.

Question:
Required backup cadence and retention for the local PostgreSQL backup strategy.
Assumption:
Provide an on-demand script plus documentation recommending daily cron usage with at least seven-day retention, leaving scheduling choice to operators.
Solution:
Shipped `scripts/backup_postgres.sh`, wired an admin trigger endpoint, documented usage/retention guidance in README/design, and highlighted mounting `/app/backups` for persistent storage.
