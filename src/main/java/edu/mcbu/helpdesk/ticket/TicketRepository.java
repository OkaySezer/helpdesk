package edu.mcbu.helpdesk.ticket;

import java.util.List;
import java.util.Optional;

/**
 * Persistence port for tickets. Kept as an interface so the domain/service layer
 * stays unit-testable (an in-memory implementation is used in tests).
 */
public interface TicketRepository {

    /** Save a new or existing ticket; assigns an id when the ticket has none. */
    Ticket save(Ticket ticket);

    Optional<Ticket> findById(long id);

    List<Ticket> findAll();
}
