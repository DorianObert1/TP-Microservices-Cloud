package com.utopios.event.service;

import com.utopios.event.model.Event;
import com.utopios.event.repository.EventRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import java.util.List;
import java.util.UUID;

@Service
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    public Event create(Event event) {
        event.setId(UUID.randomUUID().toString());
        if (event.getAvailableSeats() == 0) {
            event.setAvailableSeats(event.getCapacity());
        }
        return repository.save(event);
    }

    public Event findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found: " + id));
    }

    public List<Event> findAll() {
        return repository.findAll();
    }

    public Event update(String id, Event event) {
        findById(id);
        event.setId(id);
        return repository.save(event);
    }

    public void delete(String id) {
        findById(id);
        repository.deleteById(id);
    }

    public Event reserveSeats(String id, int quantity) {
        findById(id);
        try {
            return repository.reserveSeats(id, quantity);
        } catch (ConditionalCheckFailedException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough available seats");
        }
    }
}
