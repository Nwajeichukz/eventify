package com.example.event.repository;

import com.example.event.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;
import java.util.Optional;


public interface EventRepository extends JpaRepository<Event, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    Optional<Event> findWithLockingById(@Param("id") String id);

    @Query("SELECT e.availableTickets FROM Event e WHERE e.id = :eventId")
    Long findAvailableTicketsByEventId(@Param("eventId") String eventId);
}
