package edu.mcbu.helpdesk.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/**
 * HD-2 — Create a ticket. Plain unit tests (no Spring), fixed clock for the timestamp.
 */
class TicketServiceTest {

    private final Clock fixedClock =
            Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);
    private final TicketService service =
            new TicketService(fixedClock, new InMemoryTicketRepository());

    @Test
    void create_setsStatusNewTitleAndTimestamp() {
        Ticket ticket = service.create("Printer not working", "Office printer jams on A4");

        assertThat(ticket).isNotNull();
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.NEW);
        assertThat(ticket.getTitle()).isEqualTo("Printer not working");
        assertThat(ticket.getDescription()).isEqualTo("Office printer jams on A4");
        assertThat(ticket.getCreatedAt()).isEqualTo(LocalDateTime.now(fixedClock));
    }

    @Test
    void create_blankTitle_isRejected() {
        assertThatThrownBy(() -> service.create("   ", "missing a title"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
