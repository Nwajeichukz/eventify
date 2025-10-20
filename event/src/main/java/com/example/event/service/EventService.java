package com.example.event.service;

import com.example.event.dto.AppResponse;
import com.example.event.dto.BookingRequest;
import com.example.event.dto.EventStatus;
import com.example.event.dto.InitRequest;
import org.springframework.http.ResponseEntity;

import javax.validation.Valid;

public interface EventService {
    AppResponse<String> initializeEvent(InitRequest req);

    AppResponse<String> book(BookingRequest req);

    AppResponse<String> cancel(BookingRequest req);

    AppResponse<EventStatus> status(String eventId);
}
