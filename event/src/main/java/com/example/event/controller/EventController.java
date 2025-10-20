package com.example.event.controller;

import com.example.event.dto.AppResponse;
import com.example.event.dto.BookingRequest;
import com.example.event.dto.EventStatus;
import com.example.event.dto.InitRequest;
import com.example.event.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService eventService;

    @PostMapping("/initialize")
    public AppResponse<String> initialize(@RequestBody @Valid InitRequest req){
        return eventService.initializeEvent(req);
    }

    @PostMapping("/book")
    public AppResponse<String> book(@Valid @RequestBody BookingRequest req){
        return eventService.book(req);
    }

    @PostMapping("/cancel")
    public AppResponse<String> cancel(@Valid @RequestBody BookingRequest req){
        return eventService.cancel(req);
    }

    @GetMapping("/{eventId}/status")
    public AppResponse<EventStatus> status(@PathVariable String eventId){
        return eventService.status(eventId);
    }
}

