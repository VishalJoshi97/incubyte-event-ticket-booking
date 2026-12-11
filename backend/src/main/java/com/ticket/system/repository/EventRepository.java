package com.ticket.system.repository;

import com.ticket.system.model.Event;
import com.ticket.system.enums.EventCategory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

public interface EventRepository extends JpaRepository<Event, Long> {

    Optional<Event> findByEventCode(String eventCode);

    boolean existsByEventCode(String eventCode);

    List<Event> findByEventDateAfterOrderByEventDateAsc(
            LocalDateTime date
    );

    List<Event> findByNameContainingIgnoreCase(String name);

    List<Event> findByVenueContainingIgnoreCase(String venue);

    List<Event> findByCategory(EventCategory category);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :eventId")
    Optional<Event> findByIdForUpdate(
            @Param("eventId") Long eventId
    );

    @Query("SELECT e FROM Event e WHERE e.eventDate > :now " +
            "AND (:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
            "AND (:venue IS NULL OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :venue, '%'))) " +
            "AND (:category IS NULL OR e.category = :category) " +
            "AND (:fromDate IS NULL OR e.eventDate >= :fromDate) " +
            "AND (:toDate IS NULL OR e.eventDate <= :toDate) " +
            "AND (:minPrice IS NULL OR e.ticketPrice >= :minPrice) " +
            "AND (:maxPrice IS NULL OR e.ticketPrice <= :maxPrice) ORDER BY e.eventDate ASC")
    List<Event> search(@Param("now") LocalDateTime now, @Param("name") String name,
                       @Param("venue") String venue, @Param("category") EventCategory category,
                       @Param("fromDate") LocalDateTime fromDate, @Param("toDate") LocalDateTime toDate,
                       @Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);
}
