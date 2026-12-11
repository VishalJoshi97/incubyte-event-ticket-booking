package com.ticket.system.dto.event;

import com.ticket.system.enums.EventCategory;
import com.ticket.system.model.Event;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder
public class EventResponse {
    private Long id;
    private String eventCode;
    private String name;
    private String venue;
    private EventCategory category;
    private LocalDateTime eventDate;
    private BigDecimal ticketPrice;
    private Integer totalSeats;
    private Integer availableSeats;

    public static EventResponse from(Event event) {
        return EventResponse.builder().
                id(event.getId()).
                eventCode(event.getEventCode()).
                name(event.getName())
                .venue(event.getVenue()).category(event.getCategory()).eventDate(event.getEventDate())
                .ticketPrice(event.getTicketPrice()).totalSeats(event.getTotalSeats())
                .availableSeats(event.getAvailableSeats()).build();
    }
}
