package com.utopios.booking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    private String id;
    private String customerId;
    private String customerName;
    private String eventId;
    private String eventName;
    private String location;
    private String date;
    private int quantity;
    private double amount;
    private String ticketKey;
    private String ticketUrl;
    private String status;
    private String createdAt;
}
