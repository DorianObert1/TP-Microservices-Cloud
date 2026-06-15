package com.utopios.booking.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BookingRequest {
    @NotBlank
    private String customerId;
    @NotBlank
    private String customerName;
    @NotBlank
    private String eventId;
    @Min(1)
    private int quantity;
}
