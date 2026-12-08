DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_type t
        JOIN pg_namespace n ON n.oid = t.typnamespace
        WHERE t.typname = 'reservation_status'
          AND n.nspname = current_schema()
    ) THEN
CREATE TYPE reservation_status AS ENUM (
            'RESERVED',
            'CONFIRMED',
            'RELEASED',
            'EXPIRED'
        );
END IF;
END
$$;

CREATE TABLE IF NOT EXISTS ticket_inventories (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    tier_name VARCHAR(100) NOT NULL,
    total_quantity INTEGER NOT NULL CHECK (total_quantity >= 0),
    available_quantity INTEGER NOT NULL CHECK (available_quantity >= 0),
    reserved_quantity INTEGER NOT NULL CHECK (reserved_quantity >= 0),
    sold_quantity INTEGER NOT NULL CHECK (sold_quantity >= 0),
    price NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT chk_inventory_balance CHECK (available_quantity + reserved_quantity + sold_quantity = total_quantity)
    );

CREATE TABLE IF NOT EXISTS inventory_reservations (
    id UUID PRIMARY KEY,
    reservation_id UUID NOT NULL UNIQUE,
    ticket_inventory_id UUID NOT NULL REFERENCES ticket_inventories(id),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    status reservation_status NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE
    );

CREATE INDEX IF NOT EXISTS idx_ticket_inventories_event_id ON ticket_inventories(event_id);
CREATE INDEX IF NOT EXISTS idx_inventory_reservations_status_expires_at ON inventory_reservations(status, expires_at);