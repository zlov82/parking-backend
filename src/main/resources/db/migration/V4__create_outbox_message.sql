CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE outbox_message (
    message_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMP NOT NULL,
    telegram_id BIGINT NOT NULL,
    message_body TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    send_at TIMESTAMP,
    updated_at TIMESTAMP,
    next_retry_at TIMESTAMP NOT NULL DEFAULT now(),
    retry_count INTEGER NOT NULL DEFAULT 0,
    error_code VARCHAR(20),
    error_message TEXT,
    parking_number INTEGER,
    cleaning_date DATE
);