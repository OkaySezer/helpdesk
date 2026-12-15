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
        Ticket ticket = new Ticket(title, description, TicketStatus.NEW, createdAt);
        return repository.save(ticket);
    }

    /** All tickets. */
    public List<Ticket> list() {
        return repository.findAll();
    }

    /**
     * A single ticket by id.
     *
     * @throws TicketNotFoundException if no ticket has that id
     */
    public Ticket get(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
    }

    /** Classify a ticket with a category and priority. HD-4 (red): not implemented yet. */
    public Ticket classify(long id, TicketCategory category, TicketPriority priority) {
        return null;
    }

    private static void requireValidTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Ticket title must not be blank");
        }
    }
}
