package com.example.inventory_service.controller;

import com.example.inventory_service.dto.CreateTicketInventoryRequest;
import com.example.inventory_service.dto.TicketInventoryResponse;
import com.example.inventory_service.service.TicketInventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/ticket-inventories")
public class TicketInventoryController {
    private final TicketInventoryService ticketInventoryService;

    @PostMapping
    public ResponseEntity<TicketInventoryResponse> create(
            @RequestBody
            @Valid
            CreateTicketInventoryRequest request
    ) {
        TicketInventoryResponse response = ticketInventoryService.create(request);
        return new ResponseEntity<TicketInventoryResponse>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<TicketInventoryResponse>> findAll() {
        return ResponseEntity.ok(ticketInventoryService.findAll());
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<TicketInventoryResponse>> findByEventId(@PathVariable UUID eventId) {
        return ResponseEntity.ok(ticketInventoryService.findByEventId(eventId));
    }
}
