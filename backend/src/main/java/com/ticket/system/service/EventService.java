package com.ticket.system.service;

import com.ticket.system.dto.event.EventRequest;
import com.ticket.system.enums.EventCategory;
import com.ticket.system.exception.common.InvalidOperationException;
import com.ticket.system.model.Event;
import com.ticket.system.repository.BookingRepository;
import com.ticket.system.repository.EventRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository events;
    private final BookingRepository bookings;

    // Create a new event
    @Transactional
    public Event create(EventRequest request) {

        String code = request.getEventCode()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (events.existsByEventCode(code)) {
            throw new InvalidOperationException(
                    "Event code already exists: " + code
            );
        }

        Event event = Event.builder()
                .eventCode(code)
                .name(request.getName().trim())
                .venue(request.getVenue().trim())
                .category(request.getCategory())
                .eventDate(request.getEventDate())
                .ticketPrice(request.getTicketPrice())
                .totalSeats(request.getTotalSeats())
                .availableSeats(request.getTotalSeats())
                .build();

        return events.save(event);
    }

    // Get upcoming events
    @Transactional(readOnly = true)
    public List<Event> upcoming() {

        return events.findByEventDateAfterOrderByEventDateAsc(
                LocalDateTime.now()
        );
    }

    // Get an event by ID, including events that have already started.
    @Transactional(readOnly = true)
    public Event findById(Long id) {
        return events.findById(id)
                .orElseThrow(() -> new InvalidOperationException(
                        "Event not found with id: " + id
                ));
    }

    // Search events using filters
    @Transactional(readOnly = true)
    public List<Event> search(
            String name,
            String venue,
            EventCategory category,
            LocalDateTime from,
            LocalDateTime to,
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {

        return events.search(
                LocalDateTime.now(),
                name,
                venue,
                category,
                from,
                to,
                minPrice,
                maxPrice
        );
    }

    // Update an existing event
    @Transactional
    public Event update(Long id, EventRequest request) {

        Event event = events.findById(id)
                .orElseThrow(() -> new InvalidOperationException(
                        "Event not found with id: " + id
                ));

        String code = request.getEventCode()
                .trim()
                .toUpperCase(Locale.ROOT);

        events.findByEventCode(code)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new InvalidOperationException(
                            "Event code already exists: " + code
                    );
                });

        int sold = event.getTotalSeats() - event.getAvailableSeats();

        if (request.getTotalSeats() < sold) {
            throw new InvalidOperationException(
                    "Total seats cannot be less than tickets already booked."
            );
        }

        event.setEventCode(code);
        event.setName(request.getName().trim());
        event.setVenue(request.getVenue().trim());
        event.setCategory(request.getCategory());
        event.setEventDate(request.getEventDate());
        event.setTicketPrice(request.getTicketPrice());
        event.setTotalSeats(request.getTotalSeats());
        event.setAvailableSeats(request.getTotalSeats() - sold);

        return event;
    }

    // Delete an event
    @Transactional
    public void delete(Long id) {

        Event event = events.findById(id)
                .orElseThrow(() -> new InvalidOperationException(
                        "Event not found with id: " + id
                ));

        if (!event.getEventDate().isAfter(LocalDateTime.now())) {
            throw new InvalidOperationException(
                    "Past events cannot be deleted."
            );
        }

        if (bookings.existsByEvent_Id(id)) {
            throw new InvalidOperationException(
                    "An event with bookings cannot be deleted."
            );
        }

        events.delete(event);
    }

    // Add seats to an existing event
    @Transactional
    public Event addSeats(Long id, int seats) {

        if (seats < 1) {
            throw new InvalidOperationException(
                    "Seats must be at least 1."
            );
        }

        Event event = events.findByIdForUpdate(id)
                .orElseThrow(() -> new InvalidOperationException(
                        "Event not found with id: " + id
                ));

        if (!event.getEventDate().isAfter(LocalDateTime.now())) {
            throw new InvalidOperationException(
                    "Seats cannot be added to a started event."
            );
        }

        event.setTotalSeats(event.getTotalSeats() + seats);
        event.setAvailableSeats(event.getAvailableSeats() + seats);

        return event;
    }
}
