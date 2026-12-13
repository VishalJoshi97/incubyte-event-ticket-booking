package com.ticket.system.dto.event;

import com.ticket.system.enums.EventCategory;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class EventRequest {
    @NotBlank @Size(max = 50) private String eventCode;

    @NotBlank @Size(max = 150) private String name;

    @NotBlank @Size(max = 200) private String venue;

    @NotNull private EventCategory category;

    @NotNull @Future(message = "Can't enter past dates and times.") private LocalDateTime eventDate;

    @NotNull @DecimalMin(value = "0.00") private BigDecimal ticketPrice;

    @NotNull @Min(1) private Integer totalSeats;
}
