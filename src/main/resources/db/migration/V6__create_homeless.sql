CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE homeless (
    guid UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    telegram_file_id TEXT NOT NULL,
    user_id BIGINT NOT NULL,
    chat_id BIGINT NOT NULL,
    mime_type TEXT,
    image BYTEA NOT NULL,
    plate_number TEXT NULL,
    plate_parsed_auto BOOLEAN NULL,
    created_at TIMESTAMP DEFAULT now()
);
