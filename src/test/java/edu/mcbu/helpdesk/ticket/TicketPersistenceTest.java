package edu.mcbu.helpdesk.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/**
 * HD-3 — List and view tickets. Persistence behaviour through the repository.
 */
class TicketPersistenceTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);
    private final TicketRepository repository = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(clock, repository);

    @Test
    void create_persistsTicketWithGeneratedId() {
        Ticket ticket = service.create("Printer not working", "Office printer jams on A4");

        assertThat(ticket.getId()).isNotNull();
        assertThat(repository.findById(ticket.getId())).contains(ticket);
    }

    @Test
    void list_returnsAllCreatedTickets() {
        service.create("Printer not working", "jams");
        service.create("VPN down", "cannot connect");

        assertThat(service.list())
                .hasSize(2)
                .extracting(Ticket::getTitle)
                .containsExactlyInAnyOrder("Printer not working", "VPN down");
    }

    @Test
    void get_byId_returnsTheTicket() {
        Ticket created = service.create("Printer not working", "jams");

        assertThat(service.get(created.getId())).isEqualTo(created);
    }

    @Test
    void get_unknownId_throwsNotFound() {
        assertThatThrownBy(() -> service.get(999L))
                .isInstanceOf(TicketNotFoundException.class);
    }
}
