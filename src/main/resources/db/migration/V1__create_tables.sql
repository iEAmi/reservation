CREATE TABLE users
(
    id         BIGSERIAL PRIMARY KEY,

    username   VARCHAR(255) NOT NULL UNIQUE,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,

    created_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE slots
(
    id          BIGSERIAL PRIMARY KEY,

    is_reserved BOOLEAN     NOT NULL DEFAULT FALSE,

    start_time  TIMESTAMPTZ NOT NULL,
    end_time    TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_slots_start_time ON slots (start_time);
CREATE INDEX idx_slots_reserved_start_time ON slots (is_reserved, start_time);

CREATE TABLE reservations
(
    slot_id    BIGINT PRIMARY KEY REFERENCES slots (id),

    user_id    BIGINT      NOT NULL REFERENCES users (id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reservations_user_id ON reservations (user_id);
