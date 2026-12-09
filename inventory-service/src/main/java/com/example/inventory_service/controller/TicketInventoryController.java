package com.example.inventory_service.controller;

import com.example.inventory_service.dto.CreateTicketInventoryRequest;
import com.example.inventory_service.dto.TicketInventoryResponse;
import com.example.inventory_service.services.TicketInventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/ticket")
public class TicketInventoryController {
    private final TicketInventoryService ticketInventoryService;

    @PostMapping
    public ResponseEntity<TicketInventoryResponse> createTicket(
            @RequestBody
            @Valid
            CreateTicketInventoryRequest request
    ) {
        TicketInventoryResponse response = ticketInventoryService.createTicket(request);
        return new ResponseEntity<TicketInventoryResponse>(response, HttpStatus.CREATED);
    }
}