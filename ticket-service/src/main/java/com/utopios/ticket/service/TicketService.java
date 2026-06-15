package com.utopios.ticket.service;

import com.utopios.ticket.model.TicketRequest;
import com.utopios.ticket.model.TicketResponse;
import com.utopios.ticket.repository.TicketS3Repository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class TicketService {

    private final TicketS3Repository repository;

    public TicketService(TicketS3Repository repository) {
        this.repository = repository;
    }

    public TicketResponse generateTicket(TicketRequest request) {
        String key = buildKey(request.getBookingId());
        String content = buildTicketContent(request);
        repository.upload(key, content);
        String url = repository.generatePresignedUrl(key);
        return new TicketResponse(key, url);
    }

    public TicketResponse regenerateUrl(String bookingId) {
        String key = buildKey(bookingId);
        String url = repository.generatePresignedUrl(key);
        return new TicketResponse(key, url);
    }

    private String buildKey(String bookingId) {
        return "tickets/" + bookingId + "/ticket.txt";
    }

    private String buildTicketContent(TicketRequest r) {
        return """
                ============================================
                           BILLET - UTOPIOS TICKETS
                ============================================
                Référence réservation : %s
                Titulaire             : %s
                ============================================
                Événement  : %s
                Lieu       : %s
                Date       : %s
                Quantité   : %d place(s)
                Montant    : %.2f €
                ============================================
                Généré le  : %s
                ============================================
                """.formatted(
                r.getBookingId(),
                r.getHolderName(),
                r.getEventName(),
                r.getLocation(),
                r.getDate(),
                r.getQuantity(),
                r.getAmount(),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
        );
    }
}
