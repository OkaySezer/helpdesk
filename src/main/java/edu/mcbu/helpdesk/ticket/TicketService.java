package edu.mcbu.helpdesk.ticket;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Application service for help-desk tickets.
 *
 * <p>A {@link Clock} is injected so that time-dependent behaviour (creation
 * timestamps, SLA deadlines) is testable with {@code Clock.fixed(...)}.
 */
public class TicketService {

    private final Clock clock;

    public TicketService(Clock clock) {
        this.clock = clock;
    }

    /**
     * Create a new ticket from a requester's title and description.
     *
     * @throws IllegalArgumentException if the title is null or blank
     */
    public Ticket create(String title, String description) {
        requireValidTitle(title);
        LocalDateTime createdAt = LocalDateTime.now(clock);
        return new Ticket(title, description, TicketStatus.NEW, createdAt);
    }

    private static void requireValidTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Ticket title must not be blank");
        }
    }
}
