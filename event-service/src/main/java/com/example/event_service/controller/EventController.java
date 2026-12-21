package com.example.event_service.controller;

import com.example.event_service.dto.CreateEventRequest;
import com.example.event_service.dto.EventResponse;
import com.example.event_service.dto.UpdateEventRequest;
import com.example.event_service.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/event")
@RequiredArgsConstructor
public class EventController {
    private final EventService eventService;

    @PostMapping
    public ResponseEntity<EventResponse> create(
            @RequestBody
            @Valid
            CreateEventRequest request
    ){
        EventResponse response = eventService.create(request);
        return new ResponseEntity<EventResponse>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> findAll(){
        return ResponseEntity.ok(eventService.findAll());
    }

    @PutMapping("/{eventId}")
    public ResponseEntity<EventResponse> update(
            @PathVariable UUID eventId,
            @RequestBody
            @Valid
            UpdateEventRequest request
    ){
        return ResponseEntity.ok(eventService.update(eventId, request));
    }

    @PostMapping("/{eventId}/publish")
    public ResponseEntity<EventResponse> publish(@PathVariable UUID eventId){
        return ResponseEntity.ok(eventService.publish(eventId));
    }

    @PostMapping("/{eventId}/cancel")
    public ResponseEntity<EventResponse> cancel(@PathVariable UUID eventId){
        return ResponseEntity.ok(eventService.cancel(eventId));
    }

}
