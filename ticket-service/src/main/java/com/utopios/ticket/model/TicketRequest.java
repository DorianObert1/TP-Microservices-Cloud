package com.utopios.ticket.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TicketRequest {
    @NotBlank
    private String bookingId;
    @NotBlank
    private String holderName;
    @NotBlank
    private String eventId;
    @NotBlank
    private String eventName;
    @NotBlank
    private String location;
    @NotBlank
    private String date;
    @Min(1)
    private int quantity;
    @NotNull
    private double amount;
}
