
package com.ticket.system.controller;

import com.ticket.system.dto.booking.BookingRequest;
import com.ticket.system.dto.booking.BookingResponse;
import com.ticket.system.dto.event.EventRequest;
import com.ticket.system.dto.event.EventResponse;
import com.ticket.system.enums.EventCategory;
import com.ticket.system.exception.common.InvalidOperationException;
import com.ticket.system.security.CustomUserDetails;
import com.ticket.system.service.BookingService;
import com.ticket.system.service.EventService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;
    private final BookingService bookingService;

    // Create event (Admin only)
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<EventResponse> create(
            @Valid @RequestBody EventRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(EventResponse.from(eventService.create(request)));
    }

    // Get upcoming events
    @GetMapping
    public List<EventResponse> upcoming() {
        return eventService.upcoming()
                .stream()
                .map(EventResponse::from)
                .toList();
    }

    // Get one event, including past events saved by a user.
    @GetMapping("/{id}")
    public EventResponse getById(@PathVariable Long id) {
        return EventResponse.from(eventService.findById(id));
    }

    // Search events
    @GetMapping("/search")
    public List<EventResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String venue,
            @RequestParam(required = false) EventCategory category,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice
    ) {

        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidOperationException(
                    "from must be before to."
            );
        }

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new InvalidOperationException(
                    "minPrice must not exceed maxPrice."
            );
        }

        return eventService.search(
                        name,
                        venue,
                        category,
                        from,
                        to,
                        minPrice,
                        maxPrice
                )
                .stream()
                .map(EventResponse::from)
                .toList();
    }

    // Update event (Admin only)
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public EventResponse update(
            @PathVariable Long id,
            @Valid @RequestBody EventRequest request
    ) {
        return EventResponse.from(
                eventService.update(id, request)
        );
    }

    // Delete event (Admin only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {
        eventService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Book event
    @PostMapping("/{id}/book")
    public ResponseEntity<BookingResponse> book(
            @PathVariable Long id,
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        BookingResponse.from(
                                bookingService.book(
                                        id,
                                        user.getId(),
                                        request.getTickets()
                                )
                        )
                );
    }

    // Request DTO for adding seats
    public record SeatsRequest(
            @jakarta.validation.constraints.NotNull
            @jakarta.validation.constraints.Min(1)
            Integer seats
    ) {}

    // Add seats (Admin only)
    @PostMapping("/{id}/add-seats")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public EventResponse addSeats(
            @PathVariable Long id,
            @Valid @RequestBody SeatsRequest request
    ) {
        return EventResponse.from(
                eventService.addSeats(id, request.seats())
        );
    }
}
