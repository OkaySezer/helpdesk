package edu.mcbu.helpdesk.ticket;

import java.time.Clock;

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
     * <p>HD-2 (red): not implemented yet.
     */
    public Ticket create(String title, String description) {
        return null;
    }
}
