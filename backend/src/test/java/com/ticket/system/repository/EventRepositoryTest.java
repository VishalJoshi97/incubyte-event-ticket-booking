
package com.ticket.system.repository;

import com.ticket.system.enums.EventCategory;
import com.ticket.system.model.Event;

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
class EventRepositoryTest {

    @Autowired
    private EventRepository eventRepository;

    private EventCategory category;

    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        category = EventCategory.values()[0];

        eventRepository.saveAll(List.of(
                createEvent(
                        "EVT001",
                        "Java Developer Conference",
                        "Bengaluru",
                        category,
                        now.plusDays(5),
                        new BigDecimal("500.00")
                ),
                createEvent(
                        "EVT002",
                        "Spring Boot Workshop",
                        "Pune",
                        category,
                        now.plusDays(10),
                        new BigDecimal("300.00")
                ),
                createEvent(
                        "EVT003",
                        "Past Technology Meetup",
                        "Bengaluru",
                        category,
                        now.minusDays(5),
                        new BigDecimal("200.00")
                )
        ));

        eventRepository.flush();
    }

    private Event createEvent(
            String code,
            String name,
            String venue,
            EventCategory category,
            LocalDateTime date,
            BigDecimal price
    ) {
        return Event.builder()
                .eventCode(code)
                .name(name)
                .venue(venue)
                .category(category)
                .eventDate(date)
                .ticketPrice(price)
                .totalSeats(100)
                .availableSeats(100)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    // 1. Save and retrieve event

    @Test
    void shouldSaveAndRetrieveEvent() {
        Event event = eventRepository.findByEventCode("EVT001")
                .orElseThrow();

        assertThat(event.getName())
                .isEqualTo("Java Developer Conference");

        assertThat(event.getVenue()).isEqualTo("Bengaluru");
    }

    // 2. Find event by event code

    @Test
    void shouldFindEventByEventCode() {
        Optional<Event> result =
                eventRepository.findByEventCode("EVT002");

        assertThat(result).isPresent();
        assertThat(result.get().getName())
                .isEqualTo("Spring Boot Workshop");
    }

    // 3. Check event code existence

    @Test
    void shouldCheckIfEventCodeExists() {
        assertThat(eventRepository.existsByEventCode("EVT001"))
                .isTrue();

        assertThat(eventRepository.existsByEventCode("UNKNOWN"))
                .isFalse();
    }

    // 4. Find upcoming events in ascending date order

    @Test
    void shouldFindUpcomingEventsInDateOrder() {
        List<Event> events =
                eventRepository.findByEventDateAfterOrderByEventDateAsc(now);

        assertThat(events).hasSize(2);

        assertThat(events.get(0).getEventCode()).isEqualTo("EVT001");
        assertThat(events.get(1).getEventCode()).isEqualTo("EVT002");
    }

    // 5. Search by event name, ignoring case

    @Test
    void shouldFindEventsByNameIgnoringCase() {
        List<Event> events =
                eventRepository.findByNameContainingIgnoreCase("JAVA");

        assertThat(events).hasSize(1);
        assertThat(events.get(0).getEventCode()).isEqualTo("EVT001");
    }

    // 6. Search by venue, ignoring case

    @Test
    void shouldFindEventsByVenueIgnoringCase() {
        List<Event> events =
                eventRepository.findByVenueContainingIgnoreCase("bengaluru");

        assertThat(events).hasSize(2);
    }

    // 7. Find events by category

    @Test
    void shouldFindEventsByCategory() {
        List<Event> events =
                eventRepository.findByCategory(category);

        assertThat(events).hasSize(3);
    }

    // 8. Find event using pessimistic write lock

    @Test
    void shouldFindEventByIdForUpdate() {
        Event savedEvent =
                eventRepository.findByEventCode("EVT001")
                        .orElseThrow();

        Optional<Event> result =
                eventRepository.findByIdForUpdate(savedEvent.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getEventCode()).isEqualTo("EVT001");
    }

    // 9. Search using multiple filters

    @Test
    void shouldSearchEventsUsingMultipleFilters() {
        List<Event> events = eventRepository.search(
                now,
                "Java",
                "Bengaluru",
                category,
                now.plusDays(1),
                now.plusDays(7),
                new BigDecimal("400.00"),
                new BigDecimal("600.00")
        );

        assertThat(events).hasSize(1);
        assertThat(events.get(0).getEventCode()).isEqualTo("EVT001");
    }

    // 10. Search should exclude past events

    @Test
    void shouldExcludePastEventsFromSearch() {
        List<Event> events = eventRepository.search(
                now,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );

        assertThat(events)
                .hasSize(2)
                .allMatch(event -> event.getEventDate().isAfter(now));
    }
}
