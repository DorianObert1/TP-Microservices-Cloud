package com.utopios.event.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event {
    private String id;
    private String name;
    private String location;
    private String date;
    private int capacity;
    private int availableSeats;
    private double price;
}
