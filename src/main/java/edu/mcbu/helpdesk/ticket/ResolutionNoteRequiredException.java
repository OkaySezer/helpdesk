package edu.mcbu.helpdesk.ticket;

/** Thrown when a ticket would become Resolved without a non-blank resolution note. */
public class ResolutionNoteRequiredException extends RuntimeException {

    public ResolutionNoteRequiredException(long id) {
        super("Ticket " + id + " cannot be resolved without a resolution note");
    }
}
