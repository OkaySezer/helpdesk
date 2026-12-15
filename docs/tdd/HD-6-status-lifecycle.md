# TDD Cycle — HD-6 Status transitions (lifecycle)

- **Work item:** HD-6 (issue #6) — Status transitions / lifecycle
- **Author:** Cemil Koca
- **Test:** `TicketLifecycleTest` (plain JUnit 5 + parameterized tests, in-memory repository)

## Test description

`TicketService.transition(id, target)`:
1. allows every lifecycle move: New → Assigned → In Progress → Resolved → Closed,
   Resolved → Reopened, Closed → Reopened, Reopened → In Progress (7 parameterized cases);
2. rejects moves the lifecycle does not allow with `InvalidTransitionException` and leaves
   the status unchanged — e.g. Closed → In Progress (issue #6 AC), New → Resolved,
   In Progress → Closed, same-state Assigned → Assigned (8 parameterized cases);
3. rejects a null target with `IllegalArgumentException`;
4. throws `TicketNotFoundException` when the ticket id is unknown;
5. walks one ticket through the full lifecycle including a reopen.

## 🔴 Red

**Revision:** `91bdf13` — `HD-6 red: failing tests for ticket status transitions`
`InvalidTransitionException` and a `transition()` stub that returned the ticket unchanged
were added so the test compiles:

```
[ERROR] Tests run: 18, Failures: 17, Errors: 0, Skipped: 0 -- in ...TicketLifecycleTest
transition_validMove_changesStatus[1..7]            -> expected: ASSIGNED / IN_PROGRESS / ...
transition_invalidMove_isRejectedAndStatusUnchanged[1..8] -> Expecting code to raise a throwable
transition_nullTarget_isRejected                    -> Expecting code to raise a throwable
transition_fullLifecycleIncludingReopen             -> expected: IN_PROGRESS
```

All failures are missing behaviour, not compile/environment errors.
`transition_unknownTicket_throwsNotFound` already passed in Red because the stub reuses
`get()`, which owns the not-found rule (HD-3).

## 🟢 Green

**Revision:** `f9e96e9` — `HD-6 green: implement ticket status transitions`
`Ticket.transitionTo(target)` checks the move with a `switch` over the current status and
throws `InvalidTransitionException` before changing anything; `TicketService.transition()`
rejects a null target, loads via `get()` and saves:

```
[INFO] Tests run: 30, Failures: 0, Errors: 0, Skipped: 2   (HD-2 + HD-3 + HD-4 + HD-6; 2 Testcontainers tests skipped, no Docker)
[INFO] BUILD SUCCESS
```

## 🔧 Refactor

**Revision:** commit `HD-6 refactor: move lifecycle table into TicketStatus`
The allowed-move table moved from `Ticket` into `TicketStatus.allowedTargets()` /
`canTransitionTo()`, so the lifecycle reads as data in one place, matches the state diagram
in CLAUDE.md, and can be reused by later rules (HD-7 permissions, HD-8 resolution note,
HD-9 reopen limit). No behaviour change — same 30 tests green, 2 skipped.
