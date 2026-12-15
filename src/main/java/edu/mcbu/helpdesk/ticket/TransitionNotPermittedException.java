package edu.mcbu.helpdesk.ticket;

/** Thrown when an actor is not allowed to make an otherwise valid lifecycle move. */
public class TransitionNotPermittedException extends RuntimeException {

    public TransitionNotPermittedException(Actor actor, TicketStatus from, TicketStatus to) {
        super(actor.username() + " (" + actor.role() + ") may not move a ticket " + from + " -> " + to);
    }
}
