CREATE TYPE reservation_status AS ENUM (
    'PENDING',
    'RESERVED',
    'REJECTED',
    'CONFIRMED',
    'CANCELLED',
    'EXPIRED'
);

CREATE TABLE reservations
(
    id                  UUID PRIMARY KEY,
    ticket_inventory_id UUID                     NOT NULL,
    customer_email      VARCHAR(255)             NOT NULL,
    quantity            INTEGER                  NOT NULL CHECK (quantity > 0),
    status              reservation_status       NOT NULL DEFAULT 'PENDING',
    expires_at          TIMESTAMP WITH TIME ZONE,
    version             BIGINT                   NOT NULL DEFAULT 0,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_reservations_status_expires_at ON reservations (status, expires_at);