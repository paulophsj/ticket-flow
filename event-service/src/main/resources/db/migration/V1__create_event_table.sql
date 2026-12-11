DO
$$
BEGIN
    IF
NOT EXISTS (
        SELECT 1
        FROM pg_type t
        JOIN pg_namespace n ON n.oid = t.typnamespace
        WHERE t.typname = 'event_status'
          AND n.nspname = current_schema()
    ) THEN
CREATE TYPE event_status AS ENUM (
            'DRAFT',
            'PUBLISHED',
            'CANCELLED'
        );
END IF;
END
$$;

CREATE TABLE events
(
    id          UUID PRIMARY KEY,
    name        VARCHAR(150)             NOT NULL,
    description TEXT,
    venue       VARCHAR(150)             NOT NULL,
    city        VARCHAR(100)             NOT NULL,
    starts_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    status      event_status             NOT NULL DEFAULT 'DRAFT',
    version     BIGINT                   NOT NULL DEFAULT 0,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at  TIMESTAMP WITH TIME ZONE
);