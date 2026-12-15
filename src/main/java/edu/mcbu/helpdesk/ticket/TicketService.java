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

    /**
     * Classify a ticket with a category and priority.
     *
     * @throws IllegalArgumentException if category or priority is null
     * @throws TicketNotFoundException  if no ticket has that id
     */
    public Ticket classify(long id, TicketCategory category, TicketPriority priority) {
        if (category == null) {
            throw new IllegalArgumentException("Ticket category must not be null");
        }
        if (priority == null) {
            throw new IllegalArgumentException("Ticket priority must not be null");
        }
        Ticket ticket = get(id);
        ticket.setCategory(category);
        ticket.setPriority(priority);
        return repository.save(ticket);
    }

    /**
     * Move a ticket along the lifecycle without a permission check.
     *
     * <p>Package-private on purpose: callers outside this package must use
     * {@link #transition(long, TicketStatus, Actor)} so that HD-7 permissions
     * cannot be bypassed. Kept for the HD-6 lifecycle tests.
     *
     * @throws IllegalArgumentException   if the target status is null
     * @throws InvalidTransitionException if the lifecycle does not allow the move
     * @throws TicketNotFoundException    if no ticket has that id
     */
    Ticket transition(long id, TicketStatus target) {
        requireTarget(target);
        return move(get(id), target);
    }

    /**
     * Move a ticket to another lifecycle status on behalf of {@code actor}.
     * The lifecycle is checked first, then the actor's permission.
     *
     * @throws IllegalArgumentException          if the actor or target status is null
     * @throws InvalidTransitionException        if the lifecycle does not allow the move
     * @throws TransitionNotPermittedException   if the actor may not make this move
     * @throws TicketNotFoundException           if no ticket has that id
     */
    public Ticket transition(long id, TicketStatus target, Actor actor) {
        if (actor == null) {
            throw new IllegalArgumentException("Actor must not be null");
        }
        requireTarget(target);
        Ticket ticket = get(id);
        TicketStatus from = ticket.getStatus();
        if (!from.canTransitionTo(target)) {
            throw new InvalidTransitionException(from, target);
        }
        if (!TransitionPolicy.permits(actor, ticket, target)) {
            throw new TransitionNotPermittedException(actor, from, target);
        }
        return move(ticket, target);
    }

    /**
     * Resolve a ticket on behalf of {@code actor}, recording a resolution note.
     *
     * @throws IllegalArgumentException          if the actor is null
     * @throws InvalidTransitionException        if the ticket cannot be resolved from its status
     * @throws TransitionNotPermittedException   if the actor may not resolve it
     * @throws ResolutionNoteRequiredException   if the note is null or blank
     * @throws TicketNotFoundException           if no ticket has that id
     */
    public Ticket resolve(long id, Actor actor, String resolutionNote) {
        // HD-8 red: no behaviour yet
        return get(id);
    }

    private Ticket move(Ticket ticket, TicketStatus target) {
        ticket.transitionTo(target);
        return repository.save(ticket);
    }

    private static void requireTarget(TicketStatus target) {
        if (target == null) {
            throw new IllegalArgumentException("Target status must not be null");
        }
    }

    private static void requireValidTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Ticket title must not be blank");
        }
    }
}
