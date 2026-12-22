CREATE TABLE notifications (
    id UUID PRIMARY KEY,
    reservation_id UUID NOT NULL,
    customer_email VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    sent_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_notifications_reservation_status UNIQUE (reservation_id, status)
);
