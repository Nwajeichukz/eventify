package com.example.event.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class InitRequest {
    @NotEmpty(message = "name must not be empty")
    private String name;

    @NotEmpty(message = "totalTickets must not be empty")
    private int totalTickets;

    @NotEmpty(message = "availableTickets must not be empty")
    private int availableTickets;
}
