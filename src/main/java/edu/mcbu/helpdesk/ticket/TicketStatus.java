package edu.mcbu.helpdesk.ticket;

import java.util.EnumSet;
import java.util.Set;

/**
 * Lifecycle states of a help-desk ticket.
 * New -> Assigned -> In Progress -> Resolved -> Closed, plus Resolved/Closed -> Reopened -> In Progress.
 */
public enum TicketStatus {
    NEW,
    ASSIGNED,
    IN_PROGRESS,
    RESOLVED,
    CLOSED,
    REOPENED;

    /** The statuses a ticket may move to directly from this one (the lifecycle table). */
    public Set<TicketStatus> allowedTargets() {
        return switch (this) {
            case NEW -> EnumSet.of(ASSIGNED);
            case ASSIGNED -> EnumSet.of(IN_PROGRESS);
            case IN_PROGRESS -> EnumSet.of(RESOLVED);
            case RESOLVED -> EnumSet.of(CLOSED, REOPENED);
            case CLOSED -> EnumSet.of(REOPENED);
            case REOPENED -> EnumSet.of(IN_PROGRESS);
        };
    }

    /** Whether the lifecycle allows a direct move from this status to {@code target}. */
    public boolean canTransitionTo(TicketStatus target) {
        return allowedTargets().contains(target);
    }
}
