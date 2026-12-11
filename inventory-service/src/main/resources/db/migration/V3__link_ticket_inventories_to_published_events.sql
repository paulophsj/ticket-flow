ALTER TABLE inventory_reservations
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE published_events
    ADD COLUMN cancelled BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE ticket_inventories
    ADD CONSTRAINT fk_ticket_inventories_published_event
        FOREIGN KEY (event_id) REFERENCES published_events (event_id);
