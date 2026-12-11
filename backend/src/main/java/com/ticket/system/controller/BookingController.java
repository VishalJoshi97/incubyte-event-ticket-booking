package com.ticket.system.controller;

import com.ticket.system.dto.booking.BookingResponse;
import com.ticket.system.security.CustomUserDetails;
import com.ticket.system.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/v1/bookings") @RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @GetMapping("/me")
    public List<BookingResponse> mine(@AuthenticationPrincipal CustomUserDetails user) {
        return bookingService.mine(user.getId()).stream().map(BookingResponse::from).toList();
    }

    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails user) {
        return BookingResponse.from(bookingService.cancel(id, user.getId()));
    }
}
