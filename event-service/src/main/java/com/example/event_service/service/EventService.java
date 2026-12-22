package com.example.event_service.service;

import com.example.event_service.dto.CreateEventRequest;
import com.example.event_service.dto.EventResponse;
import com.example.event_service.dto.UpdateEventRequest;
import com.example.event_service.model.Event;
import com.example.event_service.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {
    private final ApplicationEventPublisher events;
    private final EventRepository repository;

    @Transactional
    @CacheEvict(value = "events", allEntries = true)
    public EventResponse create(CreateEventRequest request){
        Event event = new Event(
                request.name(),
                request.description(),
                request.venue(),
                request.city(),
                request.startsAt(),
                Instant.now()
        );
        repository.save(event);

        EventResponse response = new EventResponse(event);
        events.publishEvent(response);
        return response;
    }

    @Transactional(readOnly = true)
    @Cacheable("events")
    public List<EventResponse> findAll(){
        return repository.findAll().stream()
                .map(EventResponse::new)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "events", allEntries = true)
    public EventResponse update(UUID eventId, UpdateEventRequest request){
        Event event = findEvent(eventId);

        event.update(
                request.name(),
                request.description(),
                request.venue(),
                request.city(),
                request.startsAt(),
                Instant.now()
        );

        return publishChange(event);
    }

    @Transactional
    @CacheEvict(value = "events", allEntries = true)
    public EventResponse publish(UUID eventId){
        Event event = findEvent(eventId);
        event.publish(Instant.now());
        return publishChange(event);
    }

    @Transactional
    @CacheEvict(value = "events", allEntries = true)
    public EventResponse cancel(UUID eventId){
        Event event = findEvent(eventId);
        event.cancel(Instant.now());
        return publishChange(event);
    }

    private Event findEvent(UUID eventId){
        return repository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    private EventResponse publishChange(Event event){
        EventResponse response = new EventResponse(event);
        events.publishEvent(response);
        return response;
    }
}
