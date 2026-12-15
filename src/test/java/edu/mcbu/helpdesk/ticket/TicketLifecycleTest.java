package edu.mcbu.helpdesk.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * HD-6 — Status transitions (lifecycle).
 * New -> Assigned -> In Progress -> Resolved -> Closed, plus Resolved/Closed -> Reopened -> In Progress.
 */
class TicketLifecycleTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);
    private final TicketRepository repository = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(clock, repository);

    private Ticket ticketIn(TicketStatus status) {
        return repository.save(new Ticket("Printer not working", "jams", status, LocalDateTime.now(clock)));
    }

    @ParameterizedTest(name = "{0} -> {1} is allowed")
    @CsvSource({
        "NEW,         ASSIGNED",
        "ASSIGNED,    IN_PROGRESS",
        "IN_PROGRESS, RESOLVED",
        "RESOLVED,    CLOSED",
        "RESOLVED,    REOPENED",
        "CLOSED,      REOPENED",
        "REOPENED,    IN_PROGRESS"
    })
    void transition_validMove_changesStatus(TicketStatus from, TicketStatus to) {
        Ticket ticket = ticketIn(from);

        service.transition(ticket.getId(), to);

        assertThat(service.get(ticket.getId()).getStatus()).isEqualTo(to);
    }

    @ParameterizedTest(name = "{0} -> {1} is rejected")
    @CsvSource({
        "CLOSED,      IN_PROGRESS",
        "NEW,         RESOLVED",
        "NEW,         IN_PROGRESS",
        "ASSIGNED,    CLOSED",
        "IN_PROGRESS, CLOSED",
        "CLOSED,      NEW",
        "REOPENED,    RESOLVED",
        "ASSIGNED,    ASSIGNED"
    })
    void transition_invalidMove_isRejectedAndStatusUnchanged(TicketStatus from, TicketStatus to) {
        Ticket ticket = ticketIn(from);

        assertThatThrownBy(() -> service.transition(ticket.getId(), to))
                .isInstanceOf(InvalidTransitionException.class);
        assertThat(service.get(ticket.getId()).getStatus()).isEqualTo(from);
    }

    @Test
    void transition_nullTarget_isRejected() {
        Ticket ticket = ticketIn(TicketStatus.NEW);

        assertThatThrownBy(() -> service.transition(ticket.getId(), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void transition_unknownTicket_throwsNotFound() {
        assertThatThrownBy(() -> service.transition(999L, TicketStatus.ASSIGNED))
                .isInstanceOf(TicketNotFoundException.class);
    }

    @Test
    void transition_fullLifecycleIncludingReopen() {
        Ticket ticket = service.create("VPN down", "cannot connect");
        long id = ticket.getId();

        service.transition(id, TicketStatus.ASSIGNED);
        service.transition(id, TicketStatus.IN_PROGRESS);
        service.transition(id, TicketStatus.RESOLVED);
        service.transition(id, TicketStatus.CLOSED);
        service.transition(id, TicketStatus.REOPENED);
        service.transition(id, TicketStatus.IN_PROGRESS);

        assertThat(service.get(id).getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
    }
}
