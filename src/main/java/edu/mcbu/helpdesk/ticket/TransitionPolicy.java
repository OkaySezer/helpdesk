package edu.mcbu.helpdesk.ticket;

/**
 * HD-7 — who may make which lifecycle move (plain domain rule, no Spring).
 *
 * <ul>
 *   <li>to Assigned: any technician or a supervisor</li>
 *   <li>to In Progress or Resolved: only the technician the ticket is assigned to</li>
 *   <li>to Closed or Reopened: the ticket's own requester or a supervisor</li>
 * </ul>
 *
 * <p>Whether the move itself is allowed by the lifecycle is {@link TicketStatus}'s concern.
 */
public final class TransitionPolicy {

    private TransitionPolicy() {
    }

    /** Whether {@code actor} may move {@code ticket} to {@code target}. */
    public static boolean permits(Actor actor, Ticket ticket, TicketStatus target) {
        return switch (target) {
            case ASSIGNED -> isTechnician(actor) || isSupervisor(actor);
            case IN_PROGRESS, RESOLVED -> isAssignedTechnician(actor, ticket);
            case CLOSED, REOPENED -> isOwnRequester(actor, ticket) || isSupervisor(actor);
            case NEW -> false;
        };
    }

    private static boolean isTechnician(Actor actor) {
        return actor.role() == Role.TECHNICIAN;
    }

    private static boolean isSupervisor(Actor actor) {
        return actor.role() == Role.SUPERVISOR;
    }

    private static boolean isAssignedTechnician(Actor actor, Ticket ticket) {
        return isTechnician(actor) && actor.username().equals(ticket.getAssignee());
    }

    private static boolean isOwnRequester(Actor actor, Ticket ticket) {
        return actor.role() == Role.REQUESTER && actor.username().equals(ticket.getRequester());
    }
}
