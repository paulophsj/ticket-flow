CREATE TYPE payment_status AS ENUM (
    'PENDING',
    'APPROVED',
    'DECLINED',
    'CANCELLED',
    'REFUNDED'
);

CREATE TABLE payments
(
    id             UUID PRIMARY KEY,
    reservation_id UUID                     NOT NULL UNIQUE,
    amount         NUMERIC(12, 2)           NOT NULL CHECK (amount >= 0),
    status         payment_status           NOT NULL DEFAULT 'PENDING',
    version        BIGINT                   NOT NULL DEFAULT 0,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE
);
