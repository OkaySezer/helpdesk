package edu.mcbu.helpdesk.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * HD-8 — A ticket cannot become Resolved without a resolution note.
 */
class TicketResolutionNoteTest {

    private static final Actor TOM_ASSIGNED_TECH = new Actor("tom", Role.TECHNICIAN);
    private static final Actor ALICE_REQUESTER = new Actor("alice", Role.REQUESTER);
    private static final String NOTE = "Replaced the fuser unit; test page prints cleanly.";

    private final Clock clock = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);
    private final TicketRepository repository = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(clock, repository);

    /** A ticket opened by alice and assigned to tom, currently in {@code status}. */
    private Ticket ticketAssignedToTom(TicketStatus status) {
        Ticket ticket = new Ticket("Printer not working", "jams", status, LocalDateTime.now(clock));
        ticket.setRequester("alice");
        ticket.setAssignee("tom");
        return repository.save(ticket);
    }

    @Test
    void resolve_withNote_setsResolvedAndStoresNote() {
        Ticket ticket = ticketAssignedToTom(TicketStatus.IN_PROGRESS);

        service.resolve(ticket.getId(), TOM_ASSIGNED_TECH, NOTE);

        Ticket reloaded = service.get(ticket.getId());
        assertThat(reloaded.getStatus()).isEqualTo(TicketStatus.RESOLVED);
        assertThat(reloaded.getResolutionNote()).isEqualTo(NOTE);
    }

    @ParameterizedTest(name = "note [{0}] is rejected")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void resolve_withoutNote_isRejectedAndStatusUnchanged(String note) {
        Ticket ticket = ticketAssignedToTom(TicketStatus.IN_PROGRESS);

        assertThatThrownBy(() -> service.resolve(ticket.getId(), TOM_ASSIGNED_TECH, note))
                .isInstanceOf(ResolutionNoteRequiredException.class);

        Ticket reloaded = service.get(ticket.getId());
        assertThat(reloaded.getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
        assertThat(reloaded.getResolutionNote()).isNull();
    }

    @Test
    void transitionToResolved_withoutNote_isRejected() {
        Ticket ticket = ticketAssignedToTom(TicketStatus.IN_PROGRESS);

        assertThatThrownBy(() -> service.transition(ticket.getId(), TicketStatus.RESOLVED, TOM_ASSIGNED_TECH))
                .isInstanceOf(ResolutionNoteRequiredException.class);
        assertThat(service.get(ticket.getId()).getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
    }

    @Test
    void resolve_byRequester_isStillNotPermitted() {
        Ticket ticket = ticketAssignedToTom(TicketStatus.IN_PROGRESS);

        assertThatThrownBy(() -> service.resolve(ticket.getId(), ALICE_REQUESTER, NOTE))
                .isInstanceOf(TransitionNotPermittedException.class);
        assertThat(service.get(ticket.getId()).getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
    }

    @Test
    void resolve_fromAssigned_isStillAnInvalidTransition() {
        Ticket ticket = ticketAssignedToTom(TicketStatus.ASSIGNED);

        assertThatThrownBy(() -> service.resolve(ticket.getId(), TOM_ASSIGNED_TECH, NOTE))
                .isInstanceOf(InvalidTransitionException.class);
        assertThat(service.get(ticket.getId()).getStatus()).isEqualTo(TicketStatus.ASSIGNED);
    }
}
