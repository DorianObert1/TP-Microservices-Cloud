package com.utopios.booking.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class EventClient {

    private final HttpClient httpClient;
    private final Duration readTimeout;
    private final String eventServiceUrl;
    private final ObjectMapper mapper = new ObjectMapper();

    public EventClient(
            HttpClient httpClient,
            Duration readTimeoutDuration,
            @Value("${services.event-url}") String eventServiceUrl) {
        this.httpClient = httpClient;
        this.readTimeout = readTimeoutDuration;
        this.eventServiceUrl = eventServiceUrl;
    }

    public JsonNode getEvent(String eventId) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(eventServiceUrl + "/events/" + eventId))
                .timeout(readTimeout)
                .GET()
                .build();
        return exchange(request, "fetching event " + eventId);
    }

    public JsonNode reserveSeats(String eventId, int quantity) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(eventServiceUrl + "/events/" + eventId + "/reserve?quantity=" + quantity))
                .timeout(readTimeout)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        return exchange(request, "reserving seats for event " + eventId);
    }

    private JsonNode exchange(HttpRequest request, String context) {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return switch (response.statusCode()) {
                case 200, 201 -> mapper.readTree(response.body());
                case 404 -> throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Event not found while " + context);
                case 409 -> throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Not enough available seats");
                default -> throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "event-service error " + response.statusCode() + " while " + context);
            };
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "event-service unavailable: " + e.getMessage());
        }
    }
}
