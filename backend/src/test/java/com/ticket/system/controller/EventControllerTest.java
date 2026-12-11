
package com.ticket.system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticket.system.dto.event.EventRequest;
import com.ticket.system.dto.booking.BookingRequest;
import com.ticket.system.dto.booking.BookingResponse;
import com.ticket.system.enums.EventCategory;
import com.ticket.system.enums.BookingStatus;
import com.ticket.system.exception.GlobalExceptionHandler;
import com.ticket.system.model.Booking;
import com.ticket.system.model.Event;
import com.ticket.system.model.User;
import com.ticket.system.enums.Role;
import com.ticket.system.security.CustomUserDetails;
import com.ticket.system.service.BookingService;
import com.ticket.system.service.EventService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EventControllerTest {

    @Mock
    private EventService eventService;

    @Mock
    private BookingService bookingService;

    @InjectMocks
    private EventController eventController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Event event;
    private EventRequest request;

    private final EventCategory category = EventCategory.values()[0];

    @BeforeEach
    void setUp() {

        objectMapper = new ObjectMapper()
                .findAndRegisterModules();

        LocalDateTime futureDate = LocalDateTime.now().plusDays(10);

        event = Event.builder()
                .id(1L)
                .eventCode("EVT001")
                .name("Java Conference")
                .venue("Bengaluru")
                .category(category)
                .eventDate(futureDate)
                .ticketPrice(new BigDecimal("500.00"))
                .totalSeats(100)
                .availableSeats(100)
                .build();

        request = new EventRequest();
        request.setEventCode("EVT001");
        request.setName("Java Conference");
        request.setVenue("Bengaluru");
        request.setCategory(category);
        request.setEventDate(futureDate);
        request.setTicketPrice(new BigDecimal("500.00"));
        request.setTotalSeats(100);

        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(eventController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    // 1. Create event

    @Test
    void shouldCreateEvent() throws Exception {

        when(eventService.create(any(EventRequest.class)))
                .thenReturn(event);

        mockMvc.perform(post("/api/v1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventRequestJson(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventCode").value("EVT001"))
                .andExpect(jsonPath("$.name").value("Java Conference"))
                .andExpect(jsonPath("$.availableSeats").value(100));

        verify(eventService).create(any(EventRequest.class));
    }

    // 2. Get upcoming events

    @Test
    void shouldReturnUpcomingEvents() throws Exception {

        when(eventService.upcoming()).thenReturn(List.of(event));

        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].eventCode").value("EVT001"))
                .andExpect(jsonPath("$[0].name").value("Java Conference"));

        verify(eventService).upcoming();
    }

    // 3. Search events

    @Test
    void shouldSearchEvents() throws Exception {

        when(eventService.search(
                eq("Java"),
                eq("Bengaluru"),
                eq(category),
                isNull(),
                isNull(),
                isNull(),
                isNull()
        )).thenReturn(List.of(event));

        mockMvc.perform(get("/api/v1/events/search")
                        .param("name", "Java")
                        .param("venue", "Bengaluru")
                        .param("category", category.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].eventCode").value("EVT001"));

        verify(eventService).search(
                eq("Java"),
                eq("Bengaluru"),
                eq(category),
                isNull(),
                isNull(),
                isNull(),
                isNull()
        );
    }

    // 4. Reject invalid date range

    @Test
    void shouldRejectInvalidDateRange() throws Exception {

        LocalDateTime from = LocalDateTime.now().plusDays(10);
        LocalDateTime to = LocalDateTime.now().plusDays(5);

        mockMvc.perform(get("/api/v1/events/search")
                        .param("from", from.toString())
                        .param("to", to.toString()))
                .andExpect(status().isBadRequest());

        verify(eventService, never()).search(
                any(), any(), any(), any(), any(), any(), any()
        );
    }

    // 5. Reject invalid price range

    @Test
    void shouldRejectInvalidPriceRange() throws Exception {

        mockMvc.perform(get("/api/v1/events/search")
                        .param("minPrice", "1000")
                        .param("maxPrice", "500"))
                .andExpect(status().isBadRequest());

        verify(eventService, never()).search(
                any(), any(), any(), any(), any(), any(), any()
        );
    }

    // 6. Update event

    @Test
    void shouldUpdateEvent() throws Exception {

        when(eventService.update(eq(1L), any(EventRequest.class)))
                .thenReturn(event);

        mockMvc.perform(put("/api/v1/events/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventRequestJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventCode").value("EVT001"));

        verify(eventService).update(eq(1L), any(EventRequest.class));
    }

    // 7. Delete event

    @Test
    void shouldDeleteEvent() throws Exception {

        doNothing().when(eventService).delete(1L);

        mockMvc.perform(delete("/api/v1/events/1"))
                .andExpect(status().isNoContent());

        verify(eventService).delete(1L);
    }

    // 8. Reject invalid event request

    @Test
    void shouldRejectInvalidEventRequest() throws Exception {

        EventRequest invalidRequest = new EventRequest();
        invalidRequest.setEventCode("");
        invalidRequest.setName("");
        invalidRequest.setVenue("");
        invalidRequest.setCategory(category);
        invalidRequest.setEventDate(LocalDateTime.now().minusDays(1));
        invalidRequest.setTicketPrice(BigDecimal.ZERO);
        invalidRequest.setTotalSeats(0);

        mockMvc.perform(post("/api/v1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventRequestJson(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    // 9. Add seats

    @Test
    void shouldAddSeats() throws Exception {

        when(eventService.addSeats(1L, 20)).thenReturn(
                Event.builder()
                        .id(1L)
                        .eventCode("EVT001")
                        .name("Java Conference")
                        .venue("Bengaluru")
                        .category(category)
                        .eventDate(event.getEventDate())
                        .ticketPrice(event.getTicketPrice())
                        .totalSeats(120)
                        .availableSeats(120)
                        .build()
        );

        mockMvc.perform(post("/api/v1/events/1/add-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "seats": 20
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSeats").value(120));

        verify(eventService).addSeats(1L, 20);
    }

    // 10. Reject invalid seat count

    @Test
    void shouldRejectInvalidSeatCount() throws Exception {

        mockMvc.perform(post("/api/v1/events/1/add-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "seats": 0
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(eventService, never()).addSeats(anyLong(), anyInt());
    }

    @Test
    void shouldBookEventForAuthenticatedUser() {
        User account = User.builder()
                .id(7L)
                .username("attendee")
                .email("attendee@example.com")
                .password("encoded")
                .role(Role.ROLE_USER)
                .build();
        CustomUserDetails user = CustomUserDetails.build(account);
        Booking booking = Booking.builder()
                .id(11L)
                .event(event)
                .ticketCount(2)
                .unitPrice(event.getTicketPrice())
                .totalPrice(new BigDecimal("1000.00"))
                .status(BookingStatus.CONFIRMED)
                .build();
        BookingRequest bookingRequest = new BookingRequest();
        bookingRequest.setTickets(2);
        when(bookingService.book(1L, 7L, 2)).thenReturn(booking);

        ResponseEntity<BookingResponse> response = eventController.book(1L, bookingRequest, user);

        org.junit.jupiter.api.Assertions.assertEquals(201, response.getStatusCode().value());
        org.junit.jupiter.api.Assertions.assertEquals(11L, response.getBody().getId());
        org.junit.jupiter.api.Assertions.assertEquals(2, response.getBody().getTickets());
        org.junit.jupiter.api.Assertions.assertEquals(new BigDecimal("1000.00"), response.getBody().getTotalPrice());
        verify(bookingService).book(1L, 7L, 2);
    }

    private String eventRequestJson(EventRequest value) {
        return """
                {
                  "eventCode": "%s",
                  "name": "%s",
                  "venue": "%s",
                  "category": "%s",
                  "eventDate": "%s",
                  "ticketPrice": %s,
                  "totalSeats": %d
                }
                """.formatted(value.getEventCode(), value.getName(), value.getVenue(),
                value.getCategory(), value.getEventDate(), value.getTicketPrice(), value.getTotalSeats());
    }
}
