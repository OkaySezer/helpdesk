package edu.mcbu.helpdesk.ticket;

/** Thrown when a ticket is asked to move to a status its lifecycle does not allow. */
public class InvalidTransitionException extends RuntimeException {

    public InvalidTransitionException(TicketStatus from, TicketStatus to) {
        super("Invalid ticket transition: " + from + " -> " + to);
    }
}
