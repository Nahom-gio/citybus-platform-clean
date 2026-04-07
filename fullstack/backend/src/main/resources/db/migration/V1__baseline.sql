CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    display_name VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    timezone VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE IF NOT EXISTS bus_routes (
    id BIGSERIAL PRIMARY KEY,
    route_number VARCHAR(50) UNIQUE NOT NULL,
    display_name VARCHAR(255) NOT NULL,
    frequency_score DOUBLE PRECISION NOT NULL,
    status VARCHAR(50) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS bus_stops (
    id BIGSERIAL PRIMARY KEY,
    route_id BIGINT REFERENCES bus_routes(id) ON DELETE CASCADE,
    display_name VARCHAR(255) NOT NULL,
    normalized_name VARCHAR(255) NOT NULL,
    keyword_aliases VARCHAR(512),
    pinyin_full VARCHAR(256),
    pinyin_initials VARCHAR(128),
    popularity_score DOUBLE PRECISION NOT NULL
);

CREATE TABLE IF NOT EXISTS stop_search_index (
    id BIGSERIAL PRIMARY KEY,
    stop_id BIGINT REFERENCES bus_stops(id) ON DELETE CASCADE,
    search_token VARCHAR(255) NOT NULL,
    token_type VARCHAR(50) NOT NULL,
    weight DOUBLE PRECISION NOT NULL
);

CREATE TABLE IF NOT EXISTS system_settings (
    id BIGSERIAL PRIMARY KEY,
    key_name VARCHAR(150) UNIQUE NOT NULL,
    value VARCHAR(255) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    updated_by VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS reminder_preferences (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    route_id BIGINT REFERENCES bus_routes(id) ON DELETE CASCADE,
    enabled BOOLEAN NOT NULL,
    lead_minutes INTEGER NOT NULL,
    dnd_start VARCHAR(20) NOT NULL,
    dnd_end VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS reservations (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    route_id BIGINT REFERENCES bus_routes(id) ON DELETE CASCADE,
    stop_id BIGINT REFERENCES bus_stops(id) ON DELETE CASCADE,
    start_time TIMESTAMPTZ NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    category VARCHAR(100) NOT NULL,
    content VARCHAR(1024) NOT NULL,
    desensitized_content VARCHAR(1024),
    sensitivity_level VARCHAR(50) NOT NULL,
    read_flag BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS message_queue (
    id BIGSERIAL PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    payload_json TEXT NOT NULL,
    status VARCHAR(30) NOT NULL,
    retries INTEGER NOT NULL,
    next_attempt_at TIMESTAMPTZ NOT NULL,
    trace_id VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS notification_templates (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) UNIQUE NOT NULL,
    category VARCHAR(100) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    body TEXT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS workflow_definitions (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    version VARCHAR(50) NOT NULL,
    active BOOLEAN NOT NULL,
    metadata TEXT,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS workflow_nodes (
    id BIGSERIAL PRIMARY KEY,
    definition_id BIGINT REFERENCES workflow_definitions(id) ON DELETE CASCADE,
    node_key VARCHAR(150) NOT NULL,
    node_type VARCHAR(50) NOT NULL,
    order_index INTEGER NOT NULL,
    config_json TEXT
);

CREATE TABLE IF NOT EXISTS workflow_instances (
    id BIGSERIAL PRIMARY KEY,
    definition_id BIGINT REFERENCES workflow_definitions(id) ON DELETE CASCADE,
    status VARCHAR(50) NOT NULL,
    started_by VARCHAR(150) NOT NULL,
    started_at TIMESTAMPTZ NOT NULL,
    current_node VARCHAR(150),
    trace_id VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS workflow_tasks (
    id BIGSERIAL PRIMARY KEY,
    instance_id BIGINT REFERENCES workflow_instances(id) ON DELETE CASCADE,
    node_id BIGINT REFERENCES workflow_nodes(id) ON DELETE CASCADE,
    assignee_role VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL,
    due_at TIMESTAMPTZ NOT NULL,
    escalated BOOLEAN NOT NULL,
    parallel_group VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS workflow_actions (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT REFERENCES workflow_tasks(id) ON DELETE CASCADE,
    actor_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    comment VARCHAR(1000),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS workflow_escalations (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT REFERENCES workflow_tasks(id) ON DELETE CASCADE,
    rule_name VARCHAR(100) NOT NULL,
    triggered_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS cleaning_rules (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    field_name VARCHAR(150) NOT NULL,
    rule_type VARCHAR(100) NOT NULL,
    config_json TEXT,
    active BOOLEAN NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS field_dictionaries (
    id BIGSERIAL PRIMARY KEY,
    category VARCHAR(150) NOT NULL,
    dict_key VARCHAR(150) NOT NULL,
    dict_value VARCHAR(150) NOT NULL,
    version VARCHAR(50) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS source_imports (
    id BIGSERIAL PRIMARY KEY,
    source_type VARCHAR(50) NOT NULL,
    source_version VARCHAR(50) NOT NULL,
    parser_version VARCHAR(50) NOT NULL,
    mapping_version VARCHAR(50) NOT NULL,
    file_reference VARCHAR(255) NOT NULL,
    imported_by VARCHAR(150) NOT NULL,
    imported_at TIMESTAMPTZ NOT NULL,
    trace_id VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS parsed_records (
    id BIGSERIAL PRIMARY KEY,
    source_import_id BIGINT REFERENCES source_imports(id) ON DELETE CASCADE,
    raw_payload TEXT NOT NULL,
    cleaned_payload TEXT,
    status VARCHAR(50) NOT NULL,
    processed_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS parsed_record_audit (
    id BIGSERIAL PRIMARY KEY,
    record_id BIGINT REFERENCES parsed_records(id) ON DELETE CASCADE,
    rule_id BIGINT REFERENCES cleaning_rules(id) ON DELETE SET NULL,
    result VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGSERIAL PRIMARY KEY,
    actor_id BIGINT NOT NULL,
    actor_name VARCHAR(150) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(100) NOT NULL,
    metadata TEXT,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS diagnostics_reports (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(100) NOT NULL,
    severity VARCHAR(50) NOT NULL,
    payload_json TEXT,
    created_at TIMESTAMPTZ NOT NULL
);
