package com.ticket.system.repository;

import com.ticket.system.enums.BookingStatus;
import com.ticket.system.enums.EventCategory;
import com.ticket.system.enums.Role;
import com.ticket.system.model.Booking;
import com.ticket.system.model.Event;
import com.ticket.system.model.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookingRepositoryTest {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    private User user;
    private User anotherUser;
    private Event event;
    private Event anotherEvent;

    private LocalDateTime now;

    @BeforeEach
    void setUp() {

        now = LocalDateTime.now();

        user = createUser("vishal", "vishal@example.com");
        anotherUser = createUser("rahul", "rahul@example.com");

        userRepository.saveAll(List.of(user, anotherUser));
        userRepository.flush();

        event = createEvent("EVT001", "Java Conference");
        anotherEvent = createEvent("EVT002", "Spring Boot Workshop");

        eventRepository.saveAll(List.of(event, anotherEvent));
        eventRepository.flush();

        bookingRepository.saveAll(List.of(
                createBooking(
                        user,
                        event,
                        2,
                        BookingStatus.CONFIRMED,
                        now.minusDays(1)
                ),
                createBooking(
                        user,
                        anotherEvent,
                        1,
                        BookingStatus.CANCELLED,
                        now
                ),
                createBooking(
                        anotherUser,
                        event,
                        3,
                        BookingStatus.CONFIRMED,
                        now.minusHours(2)
                )
        ));

        bookingRepository.flush();
    }

    private User createUser(String username, String email) {

        return User.builder()
                .username(username)
                .email(email)
                .password("hashed-password")
                .role(Role.ROLE_USER)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private Event createEvent(String code, String name) {

        return Event.builder()
                .eventCode(code)
                .name(name)
                .venue("Bengaluru")
                .category(EventCategory.values()[0])
                .eventDate(now.plusDays(10))
                .ticketPrice(new BigDecimal("500.00"))
                .totalSeats(100)
                .availableSeats(100)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private Booking createBooking(
            User user,
            Event event,
            int tickets,
            BookingStatus status,
            LocalDateTime bookedAt
    ) {

        BigDecimal unitPrice = event.getTicketPrice();

        return Booking.builder()
                .user(user)
                .event(event)
                .ticketCount(tickets)
                .unitPrice(unitPrice)
                .totalPrice(unitPrice.multiply(
                        BigDecimal.valueOf(tickets)
                ))
                .bookedAt(bookedAt)
                .status(status)
                .build();
    }

    // 1. Find bookings by user, ordered by booking date

    @Test
    void shouldFindBookingsByUserOrderedByBookedAtDescending() {

        List<Booking> bookings =
                bookingRepository.findByUser_IdOrderByBookedAtDesc(
                        user.getId()
                );

        assertThat(bookings).hasSize(2);

        assertThat(bookings.get(0).getBookedAt())
                .isAfter(bookings.get(1).getBookedAt());
    }

    // 2. Find bookings by user and status

    @Test
    void shouldFindBookingsByUserAndStatus() {

        List<Booking> bookings =
                bookingRepository.findByUser_IdAndStatus(
                        user.getId(),
                        BookingStatus.CONFIRMED
                );

        assertThat(bookings).hasSize(1);
        assertThat(bookings.get(0).getTicketCount()).isEqualTo(2);
        assertThat(bookings.get(0).getStatus())
                .isEqualTo(BookingStatus.CONFIRMED);
    }

    // 3. Find booking by ID and user ID

    @Test
    void shouldFindBookingByIdAndUserId() {

        Booking savedBooking =
                bookingRepository.findByUser_IdAndStatus(
                        user.getId(),
                        BookingStatus.CONFIRMED
                ).get(0);

        Optional<Booking> result =
                bookingRepository.findByIdAndUser_Id(
                        savedBooking.getId(),
                        user.getId()
                );

        assertThat(result).isPresent();
        assertThat(result.get().getUser().getId())
                .isEqualTo(user.getId());
    }

    // 4. Prevent access through another user's ID

    @Test
    void shouldNotFindBookingForAnotherUser() {

        Booking savedBooking =
                bookingRepository.findByUser_IdAndStatus(
                        user.getId(),
                        BookingStatus.CONFIRMED
                ).get(0);

        Optional<Booking> result =
                bookingRepository.findByIdAndUser_Id(
                        savedBooking.getId(),
                        anotherUser.getId()
                );

        assertThat(result).isEmpty();
    }

    // 5. Find bookings by event ID

    @Test
    void shouldFindBookingsByEventId() {

        List<Booking> bookings =
                bookingRepository.findByEvent_Id(event.getId());

        assertThat(bookings).hasSize(2);
    }

    // 6. Check whether event has bookings

    @Test
    void shouldCheckIfEventHasBookings() {

        assertThat(
                bookingRepository.existsByEvent_Id(event.getId())
        ).isTrue();

        assertThat(
                bookingRepository.existsByEvent_Id(999L)
        ).isFalse();
    }

    // 7. Find booking using pessimistic write lock

    @Test
    void shouldFindBookingByIdForUpdate() {

        Booking savedBooking =
                bookingRepository.findByUser_IdAndStatus(
                        user.getId(),
                        BookingStatus.CONFIRMED
                ).get(0);

        Optional<Booking> result =
                bookingRepository.findByIdForUpdate(savedBooking.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getId())
                .isEqualTo(savedBooking.getId());
    }
}
