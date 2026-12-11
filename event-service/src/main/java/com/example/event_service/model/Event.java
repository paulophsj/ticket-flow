package com.example.event_service.model;

import com.example.event_service.enums.EventStatus;
import com.example.event_service.model.base.AuditingEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.time.Instant;

@Entity
@Getter
@Table(name = "events")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Event extends AuditingEntity {
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "venue", length = 150, nullable = false)
    private String venue;

    @Column(name = "city", length = 100, nullable = false)
    private String city;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status", nullable = false, columnDefinition = "event_status")
    private EventStatus status = EventStatus.DRAFT;

    public Event(
            String name,
            String description,
            String venue,
            String city,
            Instant startsAt,
            Instant now
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (venue == null || venue.isBlank()) {
            throw new IllegalArgumentException("Venue is required");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City is required");
        }
        if (startsAt == null || startsAt.isBefore(now)) {
            throw new IllegalArgumentException("StartsAt must be now or in the future");
        }
        this.name = name;
        this.description = description;
        this.venue = venue;
        this.city = city;
        this.startsAt = startsAt;
    }

    public void publish(Instant now) {
        requireStatus(EventStatus.DRAFT, "published");
        requireNotStarted(now);
        this.status = EventStatus.PUBLISHED;
    }

    public void cancel(Instant now) {
        requireStatus(EventStatus.PUBLISHED, "cancelled");
        requireNotStarted(now);
        this.status = EventStatus.CANCELLED;
    }

    public void update(
            String name,
            String description,
            String venue,
            String city,
            Instant startsAt,
            Instant now
    ) {
        if (status == EventStatus.CANCELLED) {
            throw new IllegalStateException("Cancelled events cannot be updated");
        }
        requireNotStarted(now);
        applyDetails(name, description, venue, city, startsAt, now);
    }

    private void applyDetails(
            String name,
            String description,
            String venue,
            String city,
            Instant startsAt,
            Instant now
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (venue == null || venue.isBlank()) {
            throw new IllegalArgumentException("Venue is required");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City is required");
        }
        if (startsAt == null || startsAt.isBefore(now)) {
            throw new IllegalArgumentException("StartsAt must be now or in the future");
        }
        this.name = name;
        this.description = description;
        this.venue = venue;
        this.city = city;
        this.startsAt = startsAt;
    }

    private void requireStatus(EventStatus expected, String action) {
        if (this.status != expected) {
            throw new IllegalStateException("Only " + expected + " events can be " + action);
        }
    }

    private void requireNotStarted(Instant now) {
        if (!startsAt.isAfter(now)) {
            throw new IllegalStateException("Event has already started");
        }
    }
}
