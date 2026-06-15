package com.utopios.booking.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.utopios.booking.client.EventClient;
import com.utopios.booking.client.TicketClient;
import com.utopios.booking.model.Booking;
import com.utopios.booking.model.BookingRequest;
import com.utopios.booking.repository.BookingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository repository;
    private final EventClient eventClient;
    private final TicketClient ticketClient;

    public BookingService(BookingRepository repository, EventClient eventClient, TicketClient ticketClient) {
        this.repository = repository;
        this.eventClient = eventClient;
        this.ticketClient = ticketClient;
    }

    public Booking create(BookingRequest request) {
        // 1. Get event details (price, availability)
        JsonNode event = eventClient.getEvent(request.getEventId());
        String eventName = event.get("name").asText();
        String location = event.get("location").asText();
        String date = event.get("date").asText();
        double price = event.get("price").asDouble();

        // 2. Calculate amount server-side
        double amount = price * request.getQuantity();

        // 3. Reserve seats (409 if not enough)
        eventClient.reserveSeats(request.getEventId(), request.getQuantity());

        // 4. Generate ticket in S3
        String bookingId = UUID.randomUUID().toString();
        JsonNode ticket = ticketClient.generateTicket(
                bookingId,
                request.getCustomerName(),
                request.getEventId(),
                eventName,
                location,
                date,
                request.getQuantity(),
                amount
        );

        // 5. Persist booking
        Booking booking = Booking.builder()
                .id(bookingId)
                .customerId(request.getCustomerId())
                .customerName(request.getCustomerName())
                .eventId(request.getEventId())
                .eventName(eventName)
                .location(location)
                .date(date)
                .quantity(request.getQuantity())
                .amount(amount)
                .ticketKey(ticket.get("ticketKey").asText())
                .ticketUrl(ticket.get("downloadUrl").asText())
                .status("CONFIRMED")
                .createdAt(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .build();

        return repository.save(booking);
    }

    public Booking findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found: " + id));
    }

    public List<Booking> findAll() {
        return repository.findAll();
    }

    public List<Booking> findByCustomer(String customerId) {
        return repository.findByCustomerId(customerId);
    }

    public void delete(String id) {
        findById(id);
        repository.deleteById(id);
    }
}
