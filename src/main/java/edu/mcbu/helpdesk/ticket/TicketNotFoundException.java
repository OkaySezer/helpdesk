package edu.mcbu.helpdesk.ticket;

/** Thrown when a ticket is looked up by an id that does not exist. */
public class TicketNotFoundException extends RuntimeException {

    public TicketNotFoundException(long id) {
        super("Ticket not found: " + id);
    }
}
