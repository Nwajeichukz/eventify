package com.example.event;

import com.example.event.dto.AppResponse;
import com.example.event.dto.BookingRequest;
import com.example.event.dto.InitRequest;
import com.example.event.enums.BookingStatus;
import com.example.event.exception.ApiException;
import com.example.event.model.Booking;
import com.example.event.model.Event;
import com.example.event.model.WaitingListEntry;
import com.example.event.repository.BookingRepository;
import com.example.event.repository.EventRepository;
import com.example.event.repository.WaitingListEntryRepository;
import com.example.event.service.impl.EventServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EventServiceImplTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private WaitingListEntryRepository waitingListRepository;

    @InjectMocks
    private EventServiceImpl eventService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldInitializeEventSuccessfully() {
        InitRequest req = new InitRequest();
        req.setName("Concert");
        req.setTotalTickets(100);
        req.setAvailableTickets(100);

        Event saved = new Event();
        saved.setId("E1");
        when(eventRepository.save(any(Event.class))).thenReturn(saved);

        AppResponse<String> res = eventService.initializeEvent(req);

        assertTrue(res.getMessage().contains("event id: E1"));
        verify(eventRepository, times(1)).save(any(Event.class));
    }

    @Test
    void shouldBookTicketSuccessfullyWhenAvailable() {
        BookingRequest req = new BookingRequest();
        req.setEventId("E1");
        req.setUserId("U1");

        Event e = new Event();
        e.setId("E1");
        e.setAvailableTickets(2);

        when(eventRepository.findWithLockingById("E1")).thenReturn(Optional.of(e));
        when(bookingRepository.findByEventIdAndUserIdAndStatus("E1", "U1", BookingStatus.CONFIRMED))
                .thenReturn(Optional.empty());
        when(waitingListRepository.findByEventIdAndUserId("E1", "U1"))
                .thenReturn(Optional.empty());
        when(eventRepository.save(any(Event.class))).thenReturn(e);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(i -> {
            Booking b = i.getArgument(0);
            b.setId("B1");
            return b;
        });

        AppResponse<String> res = eventService.book(req);
        assertTrue(res.getMessage().contains("Booking confirmed"));
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void shouldAddUserToWaitlistWhenTicketsExhausted() {
        BookingRequest req = new BookingRequest();
        req.setEventId("E1");
        req.setUserId("U1");

        Event e = new Event();
        e.setId("E1");
        e.setAvailableTickets(0);

        when(eventRepository.findWithLockingById("E1")).thenReturn(Optional.of(e));
        when(bookingRepository.findByEventIdAndUserIdAndStatus("E1", "U1", BookingStatus.CONFIRMED))
                .thenReturn(Optional.empty());
        when(waitingListRepository.findByEventIdAndUserId("E1", "U1"))
                .thenReturn(Optional.empty());
        when(waitingListRepository.countByEventId("E1")).thenReturn(0L);
        when(waitingListRepository.save(any(WaitingListEntry.class)))
                .thenAnswer(i -> i.getArgument(0));

        AppResponse<String> res = eventService.book(req);

        assertTrue(res.getMessage().contains("Added to waiting list"));
        verify(waitingListRepository).save(any(WaitingListEntry.class));
    }



    @Test
    void shouldThrowWhenEventNotFoundForStatus() {
        when(eventRepository.findById("E1")).thenReturn(Optional.empty());
        assertThrows(ApiException.class, () -> eventService.status("E1"));
    }
}