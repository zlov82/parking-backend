CREATE TABLE telegram_user (
    id BIGSERIAL PRIMARY KEY,
    telegram_id BIGINT NOT NULL,
    username VARCHAR(50),
    parking_number INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_telegram_user_telegram_id UNIQUE(telegram_id, parking_number),
    CHECK (parking_number > 0)
);
