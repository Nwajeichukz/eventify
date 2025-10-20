package com.example.event.repository;

import com.example.event.enums.BookingStatus;
import com.example.event.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, String> {
    Optional<Booking> findByEventIdAndUserIdAndStatus(String eventId, String userId, BookingStatus status);

    String countByEventIdAndStatus(String eventId, BookingStatus status);

}
