-- V2__event_applications.sql

ALTER TABLE events
    ADD COLUMN IF NOT EXISTS registration_mode VARCHAR(20) NOT NULL DEFAULT 'JOIN';

ALTER TABLE event_rsvps
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMP NOT NULL DEFAULT NOW();

CREATE TABLE IF NOT EXISTS event_registration_forms (
    id BIGSERIAL PRIMARY KEY,
    event_id BIGINT NOT NULL UNIQUE REFERENCES events(id) ON DELETE CASCADE,
    creator_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    version INTEGER NOT NULL DEFAULT 1,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS event_form_fields (
    id BIGSERIAL PRIMARY KEY,
    form_id BIGINT NOT NULL REFERENCES event_registration_forms(id) ON DELETE CASCADE,
    field_key VARCHAR(80) NOT NULL,
    label VARCHAR(120) NOT NULL,
    field_type VARCHAR(20) NOT NULL,
    required BOOLEAN NOT NULL DEFAULT FALSE,
    options_json TEXT,
    max_length INTEGER,
    file_rules_json TEXT,
    order_index INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE(form_id, field_key)
);

CREATE TABLE IF NOT EXISTS event_applications (
    id BIGSERIAL PRIMARY KEY,
    event_id BIGINT NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    applicant_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    decision_note TEXT,
    reviewer_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    submitted_at TIMESTAMP NOT NULL DEFAULT NOW(),
    reviewed_at TIMESTAMP,
    UNIQUE(event_id, applicant_id)
);

CREATE TABLE IF NOT EXISTS event_application_answers (
    id BIGSERIAL PRIMARY KEY,
    application_id BIGINT NOT NULL REFERENCES event_applications(id) ON DELETE CASCADE,
    form_field_id BIGINT NOT NULL REFERENCES event_form_fields(id) ON DELETE CASCADE,
    value_text TEXT,
    value_json TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE(application_id, form_field_id)
);

CREATE INDEX IF NOT EXISTS idx_event_applications_event_status
    ON event_applications(event_id, status, submitted_at DESC);

CREATE INDEX IF NOT EXISTS idx_event_form_fields_form_order
    ON event_form_fields(form_id, order_index ASC);
