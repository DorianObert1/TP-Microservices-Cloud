package com.utopios.event.controller;

import com.utopios.event.model.Event;
import com.utopios.event.service.EventService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Event create(@Valid @RequestBody Event event) {
        return service.create(event);
    }

    @GetMapping
    public List<Event> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Event findById(@PathVariable String id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public Event update(@PathVariable String id, @Valid @RequestBody Event event) {
        return service.update(id, event);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(id);
    }

    @PostMapping("/{id}/reserve")
    public Event reserve(@PathVariable String id, @RequestParam @Min(1) int quantity) {
        return service.reserveSeats(id, quantity);
    }
}
