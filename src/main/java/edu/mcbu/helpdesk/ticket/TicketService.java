package edu.mcbu.helpdesk.ticket;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Application service for help-desk tickets.
 *
 * <p>A {@link Clock} is injected so that time-dependent behaviour (creation
 * timestamps, SLA deadlines) is testable with {@code Clock.fixed(...)}. A
 * {@link TicketRepository} provides persistence.
 */
public class TicketService {

    private final Clock clock;
    private final TicketRepository repository;

    public TicketService(Clock clock, TicketRepository repository) {
        this.clock = clock;
        this.repository = repository;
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

    /** All tickets. HD-3 (red): not implemented yet. */
    public List<Ticket> list() {
        return null;
    }

    /** A single ticket by id. HD-3 (red): not implemented yet. */
    public Ticket get(long id) {
        return null;
    }

    private static void requireValidTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Ticket title must not be blank");
        }
    }
}
