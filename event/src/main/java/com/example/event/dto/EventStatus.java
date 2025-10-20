package com.example.event.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EventStatus {
    private long awaiting;

    private long available;

    private long totalTickets;
}
