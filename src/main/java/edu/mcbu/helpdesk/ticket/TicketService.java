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
     * Move a ticket to another lifecycle status.
     *
     * @throws IllegalArgumentException   if the target status is null
     * @throws InvalidTransitionException if the lifecycle does not allow the move
     * @throws TicketNotFoundException    if no ticket has that id
     */
    public Ticket transition(long id, TicketStatus target) {
        if (target == null) {
            throw new IllegalArgumentException("Target status must not be null");
        }
        Ticket ticket = get(id);
        ticket.transitionTo(target);
        return repository.save(ticket);
    }

    /**
     * Move a ticket to another lifecycle status on behalf of {@code actor}.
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
        if (target == null) {
            throw new IllegalArgumentException("Target status must not be null");
        }
        Ticket ticket = get(id);
        TicketStatus from = ticket.getStatus();
        if (!from.canTransitionTo(target)) {
            throw new InvalidTransitionException(from, target);
        }
        if (!isPermitted(ticket, target, actor)) {
            throw new TransitionNotPermittedException(actor, from, target);
        }
        ticket.transitionTo(target);
        return repository.save(ticket);
    }

    private static boolean isPermitted(Ticket ticket, TicketStatus target, Actor actor) {
        boolean isAssignedTechnician = actor.role() == Role.TECHNICIAN
                && actor.username().equals(ticket.getAssignee());
        boolean isOwnRequester = actor.role() == Role.REQUESTER
                && actor.username().equals(ticket.getRequester());
        boolean isSupervisor = actor.role() == Role.SUPERVISOR;
        return switch (target) {
            case ASSIGNED -> actor.role() == Role.TECHNICIAN || isSupervisor;
            case IN_PROGRESS, RESOLVED -> isAssignedTechnician;
            case CLOSED, REOPENED -> isOwnRequester || isSupervisor;
            case NEW -> false;
        };
    }

    private static void requireValidTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Ticket title must not be blank");
        }
    }
}
