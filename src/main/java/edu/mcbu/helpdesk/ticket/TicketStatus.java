package edu.mcbu.helpdesk.ticket;

/**
 * Lifecycle states of a help-desk ticket.
 * New -> Assigned -> In Progress -> Resolved -> Closed, plus Reopened (limited).
 */
public enum TicketStatus {
    NEW,
    ASSIGNED,
    IN_PROGRESS,
    RESOLVED,
    CLOSED,
    REOPENED
}
