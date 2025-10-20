package com.example.event.service.impl;

import com.example.event.dto.AppResponse;
import com.example.event.dto.BookingRequest;
import com.example.event.dto.EventStatus;
import com.example.event.dto.InitRequest;
import com.example.event.enums.BookingStatus;
import com.example.event.exception.ApiException;
import com.example.event.model.Booking;
import com.example.event.model.Event;
import com.example.event.model.WaitingListEntry;
import com.example.event.repository.BookingRepository;
import com.example.event.repository.EventRepository;
import com.example.event.repository.WaitingListEntryRepository;
import com.example.event.service.EventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final WaitingListEntryRepository waitingListRepository;

    @Override
    public AppResponse<String> initializeEvent(InitRequest req) {
        Event e = new Event();
        e.setName(req.getName());
        e.setTotalTickets(req.getTotalTickets());
        e.setAvailableTickets(req.getAvailableTickets());
        e.setVersion(0L);
        Event savedEvent = eventRepository.save(e);
        return new AppResponse<>(0, "event id: " + savedEvent.getId());
    }



    @Transactional
    @Retryable(value = OptimisticLockingFailureException.class, maxAttempts = 3)
    public AppResponse<String> book(BookingRequest bookingRequest) {
        // Validate input
        if (bookingRequest.getEventId() == null || bookingRequest.getUserId() == null) {
            throw new ApiException("Event ID and User ID are required");
        }

        // Get event with optimistic lock
        Event event = eventRepository.findWithLockingById(bookingRequest.getEventId())
                .orElseThrow(() -> new ApiException("Event not found"));

        // Check for existing confirmed booking
        Optional<Booking> existingBooking = bookingRepository.findByEventIdAndUserIdAndStatus(
                bookingRequest.getEventId(),
                bookingRequest.getUserId(),
                BookingStatus.CONFIRMED);

        if (existingBooking.isPresent()) {
            return new AppResponse<>(0, "Booking already exists: " + existingBooking.get().getId());
        }

        // Check for existing waiting list entry
        Optional<WaitingListEntry> existingWaiting = waitingListRepository.findByEventIdAndUserId(
                bookingRequest.getEventId(),
                bookingRequest.getUserId());

        if (existingWaiting.isPresent()) {
            long position = waitingListRepository.getPositionInWaitingList(
                    bookingRequest.getEventId(),
                    existingWaiting.get().getId());
            return new AppResponse<>(0, "Already on waiting list at position: " + position);
        }

        // Try to book ticket
        if (event.getAvailableTickets() > 0) {
            // Decrement available tickets
            event.setAvailableTickets(event.getAvailableTickets() - 1);
            eventRepository.save(event);

            // Create booking
            Booking booking = new Booking();
            booking.setEventId(bookingRequest.getEventId());
            booking.setUserId(bookingRequest.getUserId());
            booking.setStatus(BookingStatus.CONFIRMED);
            Booking savedBooking = bookingRepository.save(booking);

            log.info("Ticket booked successfully: {} for user: {}", savedBooking.getId(), bookingRequest.getUserId());
            return new AppResponse<>(0, "Booking confirmed: " + savedBooking.getId());
        } else {
            // Add to waiting list
            long nextPosition = waitingListRepository.countByEventId(bookingRequest.getEventId()) + 1;

            WaitingListEntry waitingEntry = new WaitingListEntry();
            waitingEntry.setEventId(bookingRequest.getEventId());
            waitingEntry.setUserId(bookingRequest.getUserId());
            waitingEntry.setPosition(nextPosition);

            WaitingListEntry savedEntry = waitingListRepository.save(waitingEntry);

            log.info("User added to waiting list: {} at position: {}", bookingRequest.getUserId(), nextPosition);
            return new AppResponse<>(0, "Added to waiting list at position: " + nextPosition);
        }
    }


    @Transactional
    public AppResponse<String> cancel(BookingRequest bookingRequest) {
        // Add null validation
        if (bookingRequest == null) {
            throw new ApiException("Booking request cannot be null");
        }
        if (bookingRequest.getEventId() == null || bookingRequest.getUserId() == null) {
            throw new ApiException("Event ID and User ID cannot be null");
        }

        try {
            Booking booking = bookingRepository.findByEventIdAndUserIdAndStatus(
                            bookingRequest.getEventId(), bookingRequest.getUserId(), BookingStatus.CONFIRMED)
                    .orElseThrow(() -> new ApiException("No confirmed booking for user"));

            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(booking);

            // Try assign to waiting list
            Optional<WaitingListEntry> next = waitingListRepository.findFirstByEventIdOrderByCreatedAtAsc(bookingRequest.getEventId());
            if (next.isPresent()) {
                WaitingListEntry winner = next.get();
                waitingListRepository.delete(winner);

                Booking b = new Booking();
                b.setEventId(bookingRequest.getEventId());
                b.setUserId(winner.getUserId());
                b.setStatus(BookingStatus.ASSIGNED_FROM_WAITLIST);
                bookingRepository.save(b);

                return new AppResponse<>("tick assigned to: " + winner.getUserId());
            } else {
                // increase availableTickets
                Event event = eventRepository.findById(bookingRequest.getEventId())
                        .orElseThrow(() -> new ApiException("Event not found"));
                event.setAvailableTickets(event.getAvailableTickets() + 1);
                eventRepository.save(event);
                return new AppResponse<>("booking cancelled");
            }
        } catch (Exception e) {
            throw new ApiException("Error cancelling booking: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public AppResponse<EventStatus> status(String eventId) {
        if (eventId == null) {
            throw new ApiException("Event ID is required");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ApiException("Event not found"));

        long waitingListCount = waitingListRepository.countByEventId(eventId);

        EventStatus status = new EventStatus(
                event.getAvailableTickets(),
                waitingListCount,
                event.getTotalTickets()
        );

        return new AppResponse<>(0, "Success", status);
    }
}
