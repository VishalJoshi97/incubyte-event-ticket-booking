package com.ticket.system.dto.booking;

import com.ticket.system.enums.BookingStatus;
import com.ticket.system.model.Booking;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder
public class BookingResponse {
    private Long id;
    private Long eventId;
    private String eventName;
    private String eventCode;
    private Integer tickets;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private LocalDateTime bookedAt;
    private BookingStatus status;

    public static BookingResponse from(Booking b) {
        return BookingResponse.builder().id(b.getId()).eventId(b.getEvent().getId()).eventName(b.getEvent().getName())
                .eventCode(b.getEvent().getEventCode()).tickets(b.getTicketCount()).unitPrice(b.getUnitPrice())
                .totalPrice(b.getTotalPrice()).bookedAt(b.getBookedAt()).status(b.getStatus()).build();
    }
}
