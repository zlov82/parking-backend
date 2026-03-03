CREATE TABLE telegram_user_cleaning (
    id BIGSERIAL PRIMARY KEY,

    telegram_user_id BIGINT NOT NULL
        REFERENCES telegram_user(id) ON DELETE CASCADE,

    cleaning_plan_id BIGINT NOT NULL
        REFERENCES cleaning_plan(id) ON DELETE CASCADE,

    telegram_id BIGINT NOT NULL,
    parking_number INTEGER NOT NULL,
    cleaning_date DATE NOT NULL,

    CONSTRAINT uq_notification UNIQUE (
        telegram_user_id,
        cleaning_plan_id,
        parking_number
    )
);