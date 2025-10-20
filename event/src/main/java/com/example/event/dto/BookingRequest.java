package com.example.event.dto;

import com.example.event.enums.BookingStatus;
import lombok.Data;

import javax.validation.constraints.NotEmpty;


@Data
public class BookingRequest {

    @NotEmpty(message = "name must not be empty")
    private String eventId;

    @NotEmpty(message = "userId must not be empty")
    private String userId;

}
