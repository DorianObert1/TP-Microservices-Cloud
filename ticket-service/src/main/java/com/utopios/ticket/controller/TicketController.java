package com.utopios.ticket.controller;

import com.utopios.ticket.model.TicketRequest;
import com.utopios.ticket.model.TicketResponse;
import com.utopios.ticket.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse generate(@Valid @RequestBody TicketRequest request) {
        return service.generateTicket(request);
    }

    @GetMapping("/{bookingId}/url")
    public TicketResponse regenerateUrl(@PathVariable String bookingId) {
        return service.regenerateUrl(bookingId);
    }
}
