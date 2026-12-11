package com.example.inventory_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Getter
@Table(name = "published_events")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PublishedEvent {

    @Id
    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "cancelled", nullable = false)
    private boolean cancelled;

    public PublishedEvent(UUID eventId) {
        this.eventId = eventId;
    }

    public void cancel() {
        this.cancelled = true;
    }
}
