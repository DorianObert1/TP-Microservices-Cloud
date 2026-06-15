package com.utopios.booking.controller;

import com.utopios.booking.model.Booking;
import com.utopios.booking.model.BookingRequest;
import com.utopios.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking create(@Valid @RequestBody BookingRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<Booking> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Booking findById(@PathVariable String id) {
        return service.findById(id);
    }

    @GetMapping("/customer/{customerId}")
    public List<Booking> findByCustomer(@PathVariable String customerId) {
        return service.findByCustomer(customerId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
