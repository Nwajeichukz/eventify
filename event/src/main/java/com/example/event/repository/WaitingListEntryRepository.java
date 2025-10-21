package com.example.event.repository;

import com.example.event.model.WaitingListEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;
import java.util.Optional;

public interface WaitingListEntryRepository extends JpaRepository<WaitingListEntry, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<WaitingListEntry> findFirstByEventIdOrderByCreatedAtAsc(String eventId);

    long countByEventId(String eventId);

    Optional<WaitingListEntry> findByEventIdAndUserId(String eventId, String userId);

    @Modifying
    @Query("UPDATE WaitingListEntry w SET w.position = w.position - 1 WHERE w.eventId = :eventId AND w.position > :position")
    void decrementPositions(@Param("eventId") String eventId, @Param("position") Long position);

    @Query("SELECT COUNT(w) + 1 FROM WaitingListEntry w WHERE w.eventId = :eventId AND w.id < :entryId ORDER BY w.position ASC")
    Long getPositionInWaitingList(@Param("eventId") String eventId, @Param("entryId") String entryId);

}
