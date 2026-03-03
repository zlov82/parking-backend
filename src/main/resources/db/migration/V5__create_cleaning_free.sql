create table cleaning_free (
    id bigserial primary key,
    cleaning_free_date DATE not null unique,
    comment TEXT,
    created_at TIMESTAMP not null DEFAULT CURRENT_TIMESTAMP
);
