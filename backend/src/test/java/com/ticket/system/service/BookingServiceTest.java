
package com.ticket.system.service;

import com.ticket.system.enums.BookingStatus;
import com.ticket.system.enums.Role;
import com.ticket.system.exception.common.ForbiddenOperationException;
import com.ticket.system.exception.common.InvalidOperationException;
import com.ticket.system.model.Booking;
import com.ticket.system.model.Event;
import com.ticket.system.model.User;
import com.ticket.system.repository.BookingRepository;
import com.ticket.system.repository.EventRepository;
import com.ticket.system.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookings;

    @Mock
    private EventRepository events;

    @Mock
    private UserRepository users;

    @InjectMocks
    private BookingService bookingService;

    private User user;
    private Event event;
    private Booking booking;

    @BeforeEach
    void setUp() {

        user = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("encoded-password")
                .role(Role.ROLE_USER)
                .build();

        event = Event.builder()
                .id(10L)
                .eventCode("EVT001")
                .name("Java Conference")
                .venue("Bengaluru")
                .eventDate(LocalDateTime.now().plusDays(10))
                .ticketPrice(new BigDecimal("500.00"))
                .totalSeats(100)
                .availableSeats(50)
                .build();

        booking = Booking.builder()
                .id(100L)
                .user(user)
                .event(event)
                .ticketCount(2)
                .unitPrice(new BigDecimal("500.00"))
                .totalPrice(new BigDecimal("1000.00"))
                .status(BookingStatus.CONFIRMED)
                .build();
    }

    // ---------------- BOOKING TESTS ----------------

    @Test
    void book_shouldCreateBookingSuccessfully() {

        when(events.findByIdForUpdate(10L))
                .thenReturn(Optional.of(event));

        when(users.findById(1L))
                .thenReturn(Optional.of(user));

        when(bookings.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Booking result = bookingService.book(10L, 1L, 2);

        assertNotNull(result);
        assertEquals(2, result.getTicketCount());
        assertEquals(BookingStatus.CONFIRMED, result.getStatus());
        assertEquals(new BigDecimal("500.00"), result.getUnitPrice());
        assertEquals(new BigDecimal("1000.00"), result.getTotalPrice());
        assertEquals(48, event.getAvailableSeats());

        verify(bookings).save(any(Booking.class));
    }

    @Test
    void book_shouldRejectZeroTickets() {

        assertThrows(
                InvalidOperationException.class,
                () -> bookingService.book(10L, 1L, 0)
        );

        verifyNoInteractions(events, users, bookings);
    }

    @Test
    void book_shouldRejectNegativeTickets() {

        assertThrows(
                InvalidOperationException.class,
                () -> bookingService.book(10L, 1L, -1)
        );

        verifyNoInteractions(events, users, bookings);
    }

    @Test
    void book_shouldRejectWhenEventDoesNotExist() {

        when(events.findByIdForUpdate(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidOperationException.class,
                () -> bookingService.book(10L, 1L, 2)
        );

        verify(users, never()).findById(anyLong());
        verify(bookings, never()).save(any());
    }

    @Test
    void book_shouldRejectPastEvents() {

        event.setEventDate(LocalDateTime.now().minusDays(1));

        when(events.findByIdForUpdate(10L))
                .thenReturn(Optional.of(event));

        assertThrows(
                InvalidOperationException.class,
                () -> bookingService.book(10L, 1L, 2)
        );

        verify(users, never()).findById(anyLong());
    }

    @Test
    void book_shouldRejectWhenTicketsExceedAvailableSeats() {

        event.setAvailableSeats(1);

        when(events.findByIdForUpdate(10L))
                .thenReturn(Optional.of(event));

        assertThrows(
                InvalidOperationException.class,
                () -> bookingService.book(10L, 1L, 2)
        );

        verify(users, never()).findById(anyLong());
    }

    @Test
    void book_shouldRejectWhenUserDoesNotExist() {

        when(events.findByIdForUpdate(10L))
                .thenReturn(Optional.of(event));

        when(users.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidOperationException.class,
                () -> bookingService.book(10L, 1L, 2)
        );

        assertEquals(50, event.getAvailableSeats());
        verify(bookings, never()).save(any());
    }

    // ---------------- MY BOOKINGS TESTS ----------------

    @Test
    void mine_shouldReturnUsersBookings() {

        List<Booking> expected = List.of(booking);

        when(bookings.findByUser_IdOrderByBookedAtDesc(1L))
                .thenReturn(expected);

        List<Booking> result = bookingService.mine(1L);

        assertEquals(1, result.size());
        assertEquals(booking, result.get(0));

        verify(bookings).findByUser_IdOrderByBookedAtDesc(1L);
    }

    // ---------------- CANCELLATION TESTS ----------------

    @Test
    void cancel_shouldCancelBookingAndRestoreSeats() {

        event.setAvailableSeats(48);

        when(bookings.findByIdForUpdate(100L))
                .thenReturn(Optional.of(booking));

        when(events.findByIdForUpdate(10L))
                .thenReturn(Optional.of(event));

        Booking result = bookingService.cancel(100L, 1L);

        assertEquals(BookingStatus.CANCELLED, result.getStatus());
        assertNotNull(result.getCancelledAt());
        assertEquals(50, event.getAvailableSeats());

        verify(bookings).findByIdForUpdate(100L);
        verify(events).findByIdForUpdate(10L);
    }

    @Test
    void cancel_shouldRejectWhenBookingDoesNotExist() {

        when(bookings.findByIdForUpdate(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidOperationException.class,
                () -> bookingService.cancel(100L, 1L)
        );

        verify(events, never()).findByIdForUpdate(anyLong());
    }

    @Test
    void cancel_shouldRejectWhenUserIsNotBookingOwner() {

        when(bookings.findByIdForUpdate(100L))
                .thenReturn(Optional.of(booking));

        assertThrows(
                ForbiddenOperationException.class,
                () -> bookingService.cancel(100L, 2L)
        );

        verify(events, never()).findByIdForUpdate(anyLong());
    }

    @Test
    void cancel_shouldRejectAlreadyCancelledBooking() {

        booking.setStatus(BookingStatus.CANCELLED);

        when(bookings.findByIdForUpdate(100L))
                .thenReturn(Optional.of(booking));

        assertThrows(
                InvalidOperationException.class,
                () -> bookingService.cancel(100L, 1L)
        );

        verify(events, never()).findByIdForUpdate(anyLong());
    }

    @Test
    void cancel_shouldRejectWhenEventHasAlreadyStarted() {

        event.setEventDate(LocalDateTime.now().minusMinutes(1));

        when(bookings.findByIdForUpdate(100L))
                .thenReturn(Optional.of(booking));

        when(events.findByIdForUpdate(10L))
                .thenReturn(Optional.of(event));

        assertThrows(
                InvalidOperationException.class,
                () -> bookingService.cancel(100L, 1L)
        );

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(50, event.getAvailableSeats());
    }

    @Test
    void cancel_shouldRejectWhenEventDoesNotExist() {

        when(bookings.findByIdForUpdate(100L))
                .thenReturn(Optional.of(booking));

        when(events.findByIdForUpdate(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidOperationException.class,
                () -> bookingService.cancel(100L, 1L)
        );

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }
}
