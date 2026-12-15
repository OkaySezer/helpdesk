package edu.mcbu.helpdesk.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/**
 * HD-7 — Transition permissions: who may move a ticket to which state.
 *
 * <p>Permission table under test (synthetic users):
 * <ul>
 *   <li>New -> Assigned: any technician or a supervisor</li>
 *   <li>Assigned/Reopened -> In Progress and In Progress -> Resolved: only the assigned technician</li>
 *   <li>Resolved -> Closed and Resolved/Closed -> Reopened: the ticket's own requester or a supervisor</li>
 * </ul>
 */
class TicketTransitionPermissionTest {

    private static final Actor ALICE_REQUESTER = new Actor("alice", Role.REQUESTER);
    private static final Actor BOB_OTHER_REQUESTER = new Actor("bob", Role.REQUESTER);
    private static final Actor TOM_ASSIGNED_TECH = new Actor("tom", Role.TECHNICIAN);
    private static final Actor TINA_OTHER_TECH = new Actor("tina", Role.TECHNICIAN);
    private static final Actor SAM_SUPERVISOR = new Actor("sam", Role.SUPERVISOR);

    private final Clock clock = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);
    private final TicketRepository repository = new InMemoryTicketRepository();
    private final TicketService service = new TicketService(clock, repository);

    /** A ticket opened by alice and assigned to tom, currently in {@code status}. */
    private Ticket aliceTicketAssignedToTom(TicketStatus status) {
        Ticket ticket = new Ticket("VPN down", "cannot connect", status, LocalDateTime.now(clock));
        ticket.setRequester("alice");
        ticket.setAssignee("tom");
        return repository.save(ticket);
    }

    private void assertRejected(Ticket ticket, TicketStatus target, Actor actor) {
        TicketStatus before = ticket.getStatus();
        assertThatThrownBy(() -> service.transition(ticket.getId(), target, actor))
                .isInstanceOf(TransitionNotPermittedException.class);
        assertThat(service.get(ticket.getId()).getStatus()).isEqualTo(before);
    }

    private void assertAllowed(Ticket ticket, TicketStatus target, Actor actor) {
        service.transition(ticket.getId(), target, actor);
        assertThat(service.get(ticket.getId()).getStatus()).isEqualTo(target);
    }

    // --- Resolve (issue #7 acceptance criteria) ---

    @Test
    void requester_cannotResolveOwnTicket() {
        assertRejected(aliceTicketAssignedToTom(TicketStatus.IN_PROGRESS), TicketStatus.RESOLVED, ALICE_REQUESTER);
    }

    @Test
    void assignedTechnician_canResolve() {
        // HD-8: resolving now requires a resolution note, so this goes through resolve()
        Ticket ticket = aliceTicketAssignedToTom(TicketStatus.IN_PROGRESS);

        service.resolve(ticket.getId(), TOM_ASSIGNED_TECH, "Reset the VPN profile.");

        assertThat(service.get(ticket.getId()).getStatus()).isEqualTo(TicketStatus.RESOLVED);
    }

    @Test
    void otherTechnician_cannotResolveSomeoneElsesTicket() {
        assertRejected(aliceTicketAssignedToTom(TicketStatus.IN_PROGRESS), TicketStatus.RESOLVED, TINA_OTHER_TECH);
    }

    @Test
    void supervisor_cannotResolve() {
        assertRejected(aliceTicketAssignedToTom(TicketStatus.IN_PROGRESS), TicketStatus.RESOLVED, SAM_SUPERVISOR);
    }

    // --- Assign and start work ---

    @Test
    void requester_cannotAssign() {
        assertRejected(aliceTicketAssignedToTom(TicketStatus.NEW), TicketStatus.ASSIGNED, ALICE_REQUESTER);
    }

    @Test
    void technicianOrSupervisor_canAssign() {
        assertAllowed(aliceTicketAssignedToTom(TicketStatus.NEW), TicketStatus.ASSIGNED, TINA_OTHER_TECH);
        assertAllowed(aliceTicketAssignedToTom(TicketStatus.NEW), TicketStatus.ASSIGNED, SAM_SUPERVISOR);
    }

    @Test
    void onlyAssignedTechnician_canStartWork() {
        assertRejected(aliceTicketAssignedToTom(TicketStatus.ASSIGNED), TicketStatus.IN_PROGRESS, ALICE_REQUESTER);
        assertRejected(aliceTicketAssignedToTom(TicketStatus.ASSIGNED), TicketStatus.IN_PROGRESS, TINA_OTHER_TECH);
        assertAllowed(aliceTicketAssignedToTom(TicketStatus.ASSIGNED), TicketStatus.IN_PROGRESS, TOM_ASSIGNED_TECH);
    }

    @Test
    void onlyAssignedTechnician_canResumeReopenedTicket() {
        assertRejected(aliceTicketAssignedToTom(TicketStatus.REOPENED), TicketStatus.IN_PROGRESS, ALICE_REQUESTER);
        assertAllowed(aliceTicketAssignedToTom(TicketStatus.REOPENED), TicketStatus.IN_PROGRESS, TOM_ASSIGNED_TECH);
    }

    // --- Close and reopen ---

    @Test
    void ownRequesterOrSupervisor_canClose() {
        assertAllowed(aliceTicketAssignedToTom(TicketStatus.RESOLVED), TicketStatus.CLOSED, ALICE_REQUESTER);
        assertAllowed(aliceTicketAssignedToTom(TicketStatus.RESOLVED), TicketStatus.CLOSED, SAM_SUPERVISOR);
    }

    @Test
    void technicianOrOtherRequester_cannotClose() {
        assertRejected(aliceTicketAssignedToTom(TicketStatus.RESOLVED), TicketStatus.CLOSED, TOM_ASSIGNED_TECH);
        assertRejected(aliceTicketAssignedToTom(TicketStatus.RESOLVED), TicketStatus.CLOSED, BOB_OTHER_REQUESTER);
    }

    @Test
    void ownRequesterOrSupervisor_canReopen() {
        assertAllowed(aliceTicketAssignedToTom(TicketStatus.CLOSED), TicketStatus.REOPENED, ALICE_REQUESTER);
        assertAllowed(aliceTicketAssignedToTom(TicketStatus.RESOLVED), TicketStatus.REOPENED, SAM_SUPERVISOR);
    }

    @Test
    void technicianOrOtherRequester_cannotReopen() {
        assertRejected(aliceTicketAssignedToTom(TicketStatus.CLOSED), TicketStatus.REOPENED, TOM_ASSIGNED_TECH);
        assertRejected(aliceTicketAssignedToTom(TicketStatus.CLOSED), TicketStatus.REOPENED, BOB_OTHER_REQUESTER);
    }

    // --- Interaction with the lifecycle (HD-6) and input validation ---

    @Test
    void lifecycleIsCheckedBeforePermissions() {
        Ticket closed = aliceTicketAssignedToTom(TicketStatus.CLOSED);

        assertThatThrownBy(() -> service.transition(closed.getId(), TicketStatus.IN_PROGRESS, TOM_ASSIGNED_TECH))
                .isInstanceOf(InvalidTransitionException.class);
    }

    @Test
    void nullActor_isRejected() {
        Ticket ticket = aliceTicketAssignedToTom(TicketStatus.IN_PROGRESS);

        assertThatThrownBy(() -> service.transition(ticket.getId(), TicketStatus.RESOLVED, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
