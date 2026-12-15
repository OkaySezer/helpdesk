package edu.mcbu.helpdesk.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/**
 * HD-4 — Classify a ticket (category, priority).
 */
class TicketClassificationTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);
    private final TicketService service = new TicketService(clock, new InMemoryTicketRepository());

    @Test
    void classify_setsCategoryAndPriority() {
        Ticket created = service.create("Printer not working", "jams");

        service.classify(created.getId(), TicketCategory.HARDWARE, TicketPriority.HIGH);

        Ticket reloaded = service.get(created.getId());
        assertThat(reloaded.getCategory()).isEqualTo(TicketCategory.HARDWARE);
        assertThat(reloaded.getPriority()).isEqualTo(TicketPriority.HIGH);
    }

    @Test
    void classify_nullCategory_isRejected() {
        Ticket created = service.create("Printer not working", "jams");

        assertThatThrownBy(() -> service.classify(created.getId(), null, TicketPriority.HIGH))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void classify_nullPriority_isRejected() {
        Ticket created = service.create("Printer not working", "jams");

        assertThatThrownBy(() -> service.classify(created.getId(), TicketCategory.HARDWARE, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void classify_unknownTicket_throwsNotFound() {
        assertThatThrownBy(() -> service.classify(999L, TicketCategory.HARDWARE, TicketPriority.HIGH))
                .isInstanceOf(TicketNotFoundException.class);
    }
}
