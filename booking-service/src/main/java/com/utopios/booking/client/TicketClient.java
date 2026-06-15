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
import java.util.Map;

@Component
public class TicketClient {

    private final HttpClient httpClient;
    private final Duration readTimeout;
    private final String ticketServiceUrl;
    private final ObjectMapper mapper = new ObjectMapper();

    public TicketClient(
            HttpClient httpClient,
            Duration readTimeoutDuration,
            @Value("${services.ticket-url}") String ticketServiceUrl) {
        this.httpClient = httpClient;
        this.readTimeout = readTimeoutDuration;
        this.ticketServiceUrl = ticketServiceUrl;
    }

    public JsonNode generateTicket(String bookingId, String holderName, String eventId,
                                   String eventName, String location, String date,
                                   int quantity, double amount) {
        try {
            Map<String, Object> body = Map.of(
                    "bookingId", bookingId,
                    "holderName", holderName,
                    "eventId", eventId,
                    "eventName", eventName,
                    "location", location,
                    "date", date,
                    "quantity", quantity,
                    "amount", amount
            );
            String json = mapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ticketServiceUrl + "/tickets"))
                    .timeout(readTimeout)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 201) {
                return mapper.readTree(response.body());
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "ticket-service error " + response.statusCode());
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "ticket-service unavailable: " + e.getMessage());
        }
    }
}
