
package com.ticket.system.service;

import com.ticket.system.enums.BookingStatus;
import com.ticket.system.exception.common.ForbiddenOperationException;
import com.ticket.system.exception.common.InvalidOperationException;
import com.ticket.system.model.Booking;
import com.ticket.system.model.Event;
import com.ticket.system.model.User;
import com.ticket.system.repository.BookingRepository;
import com.ticket.system.repository.EventRepository;
import com.ticket.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookings;
    private final EventRepository events;
    private final UserRepository users;

    @Transactional
    public Booking book(Long eventId, Long userId, int tickets) {

        if (tickets < 1) {
            throw new InvalidOperationException(
                    "Ticket count must be at least 1."
            );
        }

        Event event = events.findByIdForUpdate(eventId)
                .orElseThrow(() -> new InvalidOperationException(
                        "Event not found with id: " + eventId
                ));

        if (!event.getEventDate().isAfter(LocalDateTime.now())) {
            throw new InvalidOperationException(
                    "Past or started events cannot be booked."
            );
        }

        if (tickets > event.getAvailableSeats()) {
            throw new InvalidOperationException(
                    "Requested tickets exceed available seats."
            );
        }

        User user = users.findById(userId)
                .orElseThrow(() -> new InvalidOperationException(
                        "User not found."
                ));

        event.setAvailableSeats(event.getAvailableSeats() - tickets);

        Booking booking = Booking.builder()
                .user(user)
                .event(event)
                .ticketCount(tickets)
                .unitPrice(event.getTicketPrice())
                .totalPrice(
                        event.getTicketPrice()
                                .multiply(java.math.BigDecimal.valueOf(tickets))
                )
                .status(BookingStatus.CONFIRMED)
                .build();

        return bookings.save(booking);
    }

    @Transactional(readOnly = true)
    public List<Booking> mine(Long userId) {
        return bookings.findByUser_IdOrderByBookedAtDesc(userId);
    }

    @Transactional
    public Booking cancel(Long bookingId, Long userId) {

        Booking booking = bookings.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new InvalidOperationException(
                        "Booking not found with id: " + bookingId
                ));

        if (!booking.getUser().getId().equals(userId)) {
            throw new ForbiddenOperationException(
                    "Only the user who made this booking can cancel it."
            );
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new InvalidOperationException(
                    "Booking has already been cancelled."
            );
        }

        Event event = events.findByIdForUpdate(booking.getEvent().getId())
                .orElseThrow(() -> new InvalidOperationException(
                        "Event not found."
                ));

        if (!event.getEventDate().isAfter(LocalDateTime.now())) {
            throw new InvalidOperationException(
                    "Bookings can only be cancelled before the event starts."
            );
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());

        event.setAvailableSeats(
                event.getAvailableSeats() + booking.getTicketCount()
        );

        return booking;
    }
}
