
package com.ticket.system.controller;

import com.ticket.system.enums.BookingStatus;
import com.ticket.system.enums.EventCategory;
import com.ticket.system.enums.Role;
import com.ticket.system.model.Booking;
import com.ticket.system.model.Event;
import com.ticket.system.model.User;
import com.ticket.system.security.CustomUserDetails;
import com.ticket.system.service.BookingService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BookingControllerTest {

    @Mock
    private BookingService bookingService;

    @InjectMocks
    private BookingController bookingController;

    private MockMvc mockMvc;
    private CustomUserDetails currentUser;
    private Booking booking;
    private Event event;

    @BeforeEach
    void setUp() {

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("encoded-password")
                .role(Role.ROLE_USER)
                .build();

        currentUser = CustomUserDetails.build(user);

        event = Event.builder()
                .id(10L)
                .name("Test event")
                .eventCode("TEST-001")
                .category(EventCategory.CONCERT)
                .build();

        booking = Booking.builder()
                .id(100L)
                .event(event)
                .ticketCount(2)
                .unitPrice(new BigDecimal("500.00"))
                .totalPrice(new BigDecimal("1000.00"))
                .status(BookingStatus.CONFIRMED)
                .bookedAt(LocalDateTime.now())
                .build();

        mockMvc = MockMvcBuilders
                .standaloneSetup(bookingController)
                .setCustomArgumentResolvers(
                        new AuthenticationPrincipalArgumentResolver()
                )
                .build();
    }

    private void authenticateUser() {

        var authentication = new UsernamePasswordAuthenticationToken(
                currentUser,
                null,
                currentUser.getAuthorities()
        );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);

        SecurityContextHolder.setContext(context);
    }

    // ---------------- MY BOOKINGS TESTS ----------------

    @Test
    void mine_shouldReturnCurrentUsersBookings() throws Exception {

        authenticateUser();

        when(bookingService.mine(1L))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/api/v1/bookings/me"))
                .andExpect(status().isOk());

        verify(bookingService).mine(1L);
    }

    @Test
    void mine_shouldReturnEmptyListWhenNoBookingsExist() throws Exception {

        authenticateUser();

        when(bookingService.mine(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/bookings/me"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(bookingService).mine(1L);
    }

    // ---------------- CANCELLATION TESTS ----------------

    @Test
    void cancel_shouldCancelBookingSuccessfully() throws Exception {

        authenticateUser();

        booking.setStatus(BookingStatus.CANCELLED);

        when(bookingService.cancel(100L, 1L))
                .thenReturn(booking);

        mockMvc.perform(post("/api/v1/bookings/100/cancel"))
                .andExpect(status().isOk());

        verify(bookingService).cancel(100L, 1L);
    }

    @Test
    void cancel_shouldPassCorrectBookingIdAndUserId() throws Exception {

        authenticateUser();

        when(bookingService.cancel(200L, 1L))
                .thenReturn(booking);

        mockMvc.perform(post("/api/v1/bookings/200/cancel"))
                .andExpect(status().isOk());

        verify(bookingService).cancel(200L, 1L);
    }

    @org.junit.jupiter.api.AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}
