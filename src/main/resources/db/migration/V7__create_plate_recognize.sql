CREATE TABLE plate_recognize (
    id BIGSERIAL PRIMARY KEY,
    telegram_file_id TEXT NOT NULL,
    recognize_answer TEXT NOT NULL
);