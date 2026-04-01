CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    phone VARCHAR(30),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_phone ON users(phone);

CREATE TABLE IF NOT EXISTS service_centers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    type VARCHAR(40) NOT NULL,
    address VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_centers_type ON service_centers(type);

CREATE TABLE IF NOT EXISTS service_definitions (
    id BIGSERIAL PRIMARY KEY,
    center_id BIGINT NOT NULL REFERENCES service_centers(id),
    name VARCHAR(120) NOT NULL,
    code VARCHAR(40) NOT NULL,
    average_service_minutes INTEGER NOT NULL,
    counters INTEGER NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_service_center_code UNIQUE(center_id, code)
);

CREATE INDEX IF NOT EXISTS idx_service_center ON service_definitions(center_id);

CREATE TABLE IF NOT EXISTS slots (
    id BIGSERIAL PRIMARY KEY,
    service_id BIGINT NOT NULL REFERENCES service_definitions(id),
    slot_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    capacity INTEGER NOT NULL,
    booked_count INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL,
    version BIGINT,
    CONSTRAINT uk_slot_unique UNIQUE(service_id, slot_date, start_time)
);

CREATE INDEX IF NOT EXISTS idx_slot_service_date ON slots(service_id, slot_date);

CREATE TABLE IF NOT EXISTS queue_control (
    id BIGSERIAL PRIMARY KEY,
    queue_key VARCHAR(120) NOT NULL UNIQUE,
    paused BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS queue_entries (
    id BIGSERIAL PRIMARY KEY,
    token_number VARCHAR(80) NOT NULL,
    user_id BIGINT NOT NULL REFERENCES users(id),
    center_id BIGINT NOT NULL REFERENCES service_centers(id),
    service_id BIGINT NOT NULL REFERENCES service_definitions(id),
    slot_id BIGINT REFERENCES slots(id),
    status VARCHAR(20) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    queue_date DATE NOT NULL,
    queue_key VARCHAR(120) NOT NULL,
    estimated_wait_minutes INTEGER,
    near_notification_sent BOOLEAN NOT NULL DEFAULT FALSE,
    called_by_counter VARCHAR(40),
    enqueued_at TIMESTAMP NOT NULL,
    called_at TIMESTAMP,
    completed_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_queue_key_status ON queue_entries(queue_key, status);
CREATE INDEX IF NOT EXISTS idx_queue_user ON queue_entries(user_id);
CREATE INDEX IF NOT EXISTS idx_queue_date ON queue_entries(queue_date);

CREATE TABLE IF NOT EXISTS queue_history (
    id BIGSERIAL PRIMARY KEY,
    queue_entry_id BIGINT NOT NULL REFERENCES queue_entries(id),
    status VARCHAR(20) NOT NULL,
    remarks VARCHAR(255),
    changed_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_history_entry ON queue_history(queue_entry_id, changed_at);

CREATE TABLE IF NOT EXISTS admins (
    id BIGSERIAL PRIMARY KEY,
    admin_id BIGINT NOT NULL REFERENCES users(id),
    center_id BIGINT NOT NULL REFERENCES service_centers(id),
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT uk_admin_center UNIQUE(admin_id, center_id)
);
