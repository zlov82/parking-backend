create table cleaning_plan (
    id bigserial primary key,
    cleaning_date DATE not null unique, -- одна уборка в день
    parking_from INTEGER not null,
    parking_to INTEGER not null,
    comment TEXT,
    created_at TIMESTAMP not null DEFAULT CURRENT_TIMESTAMP,
    CHECK (parking_from <= parking_to),
    CHECK (parking_from > 0),
    CHECK (parking_to > 0)
);
