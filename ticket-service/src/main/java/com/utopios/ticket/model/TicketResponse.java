package com.utopios.ticket.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TicketResponse {
    private String ticketKey;
    private String downloadUrl;
}
