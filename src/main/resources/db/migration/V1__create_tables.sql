CREATE TABLE users
(
    id         SERIAL PRIMARY KEY,

    username   VARCHAR(255) NOT NULL UNIQUE,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,

    created_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE available_slots
(
    id          SERIAL PRIMARY KEY,

    is_reserved BOOLEAN     NOT NULL DEFAULT FALSE,

    start_time  TIMESTAMPTZ NOT NULL,
    end_time    TIMESTAMPTZ NOT NULL,
);

CREATE INDEX idx_available_slots_start_time ON available_slots (start_time);
CREATE INDEX idx_available_slots_reserved_start_time ON available_slots (is_reserved, start_time);

CREATE TABLE reservations
(
    id           SERIAL PRIMARY KEY,
    user_id      BIGINT      NOT NULL REFERENCES users (id),
    slot_id      BIGINT      NOT NULL UNIQUE REFERENCES available_slots (id),
    status       VARCHAR(32) NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cancelled_at TIMESTAMPTZ
);

CREATE INDEX idx_reservations_user_id ON reservations (user_id);
