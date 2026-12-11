
package com.ticket.system.service;

import com.ticket.system.dto.event.EventRequest;
import com.ticket.system.enums.EventCategory;
import com.ticket.system.exception.common.InvalidOperationException;
import com.ticket.system.model.Event;
import com.ticket.system.repository.BookingRepository;
import com.ticket.system.repository.EventRepository;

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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository events;

    @Mock
    private BookingRepository bookings;

    @InjectMocks
    private EventService eventService;

    private EventRequest request;
    private Event event;
    private LocalDateTime futureDate;

    private final EventCategory category = EventCategory.values()[0];

    @BeforeEach
    void setUp() {
        futureDate = LocalDateTime.now().plusDays(10);

        request = new EventRequest();
        request.setEventCode("EVT001");
        request.setName("Java Conference");
        request.setVenue("Bengaluru");
        request.setCategory(category);
        request.setEventDate(futureDate);
        request.setTicketPrice(new BigDecimal("500.00"));
        request.setTotalSeats(100);

        event = Event.builder()
                .id(1L)
                .eventCode("EVT001")
                .name("Java Conference")
                .venue("Bengaluru")
                .category(category)
                .eventDate(futureDate)
                .ticketPrice(new BigDecimal("500.00"))
                .totalSeats(100)
                .availableSeats(70)
                .build();
    }

    // 1. Create event successfully

    @Test
    void shouldCreateEventSuccessfully() {

        when(events.existsByEventCode("EVT001"))
                .thenReturn(false);

        when(events.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventService.create(request);

        assertThat(result.getEventCode()).isEqualTo("EVT001");
        assertThat(result.getTotalSeats()).isEqualTo(100);
        assertThat(result.getAvailableSeats()).isEqualTo(100);

        verify(events).save(any(Event.class));
    }

    // 2. Reject duplicate event code

    @Test
    void shouldRejectDuplicateEventCode() {

        when(events.existsByEventCode("EVT001"))
                .thenReturn(true);

        assertThrows(
                InvalidOperationException.class,
                () -> eventService.create(request)
        );

        verify(events, never()).save(any(Event.class));
    }

    // 3. Return upcoming events

    @Test
    void shouldReturnUpcomingEvents() {

        when(events.findByEventDateAfterOrderByEventDateAsc(any()))
                .thenReturn(List.of(event));

        List<Event> result = eventService.upcoming();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEventCode()).isEqualTo("EVT001");
    }

    // 4. Search events

    @Test
    void shouldSearchEventsUsingFilters() {

        when(events.search(
                any(LocalDateTime.class),
                eq("Java"),
                eq("Bengaluru"),
                eq(category),
                any(),
                any(),
                any(),
                any()
        )).thenReturn(List.of(event));

        List<Event> result = eventService.search(
                "Java",
                "Bengaluru",
                category,
                null,
                null,
                null,
                null
        );

        assertThat(result).hasSize(1);

        verify(events).search(
                any(LocalDateTime.class),
                eq("Java"),
                eq("Bengaluru"),
                eq(category),
                isNull(),
                isNull(),
                isNull(),
                isNull()
        );
    }

    // 5. Update event and preserve sold seats

    @Test
    void shouldUpdateEventAndPreserveSoldSeats() {

        when(events.findById(1L)).thenReturn(Optional.of(event));
        when(events.findByEventCode("EVT001"))
                .thenReturn(Optional.of(event));

        request.setTotalSeats(120);

        Event result = eventService.update(1L, request);

        assertThat(result.getTotalSeats()).isEqualTo(120);
        assertThat(result.getAvailableSeats()).isEqualTo(90);
    }

    // 6. Reject duplicate event code during update

    @Test
    void shouldRejectDuplicateEventCodeDuringUpdate() {

        Event anotherEvent = Event.builder()
                .id(2L)
                .eventCode("EVT002")
                .build();

        request.setEventCode("EVT002");

        when(events.findById(1L)).thenReturn(Optional.of(event));
        when(events.findByEventCode("EVT002"))
                .thenReturn(Optional.of(anotherEvent));

        assertThrows(
                InvalidOperationException.class,
                () -> eventService.update(1L, request)
        );
    }

    // 7. Reject total seats below already booked seats

    @Test
    void shouldRejectSeatReductionBelowBookedSeats() {

        when(events.findById(1L)).thenReturn(Optional.of(event));
        when(events.findByEventCode("EVT001"))
                .thenReturn(Optional.of(event));

        request.setTotalSeats(20);

        assertThrows(
                InvalidOperationException.class,
                () -> eventService.update(1L, request)
        );
    }

    // 8. Reject deletion when bookings exist

    @Test
    void shouldRejectDeletionWhenBookingsExist() {

        when(events.findById(1L)).thenReturn(Optional.of(event));
        when(bookings.existsByEvent_Id(1L)).thenReturn(true);

        assertThrows(
                InvalidOperationException.class,
                () -> eventService.delete(1L)
        );

        verify(events, never()).delete(any(Event.class));
    }

    // 9. Add seats successfully

    @Test
    void shouldAddSeatsSuccessfully() {

        when(events.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        Event result = eventService.addSeats(1L, 20);

        assertThat(result.getTotalSeats()).isEqualTo(120);
        assertThat(result.getAvailableSeats()).isEqualTo(90);

        verify(events).findByIdForUpdate(1L);
    }

    // 10. Reject invalid seat additions

    @Test
    void shouldRejectZeroSeats() {

        assertThrows(
                InvalidOperationException.class,
                () -> eventService.addSeats(1L, 0)
        );

        verify(events, never()).findByIdForUpdate(any());
    }

    // 11. Reject adding seats to past event

    @Test
    void shouldRejectAddingSeatsToPastEvent() {

        event.setEventDate(LocalDateTime.now().minusDays(1));

        when(events.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        assertThrows(
                InvalidOperationException.class,
                () -> eventService.addSeats(1L, 10)
        );
    }

    // 12. Reject deletion of past event

    @Test
    void shouldRejectDeletingPastEvent() {

        event.setEventDate(LocalDateTime.now().minusDays(1));

        when(events.findById(1L)).thenReturn(Optional.of(event));

        assertThrows(
                InvalidOperationException.class,
                () -> eventService.delete(1L)
        );

        verify(bookings, never()).existsByEvent_Id(any());
        verify(events, never()).delete(any(Event.class));
    }
}
