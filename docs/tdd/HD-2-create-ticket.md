# TDD Cycle — HD-2 Create a ticket

- **Work item:** HD-2 (issue #2) — Create a ticket
- **Author:** Okay Sezer
- **Test:** `TicketServiceTest` (plain JUnit 5, no Spring; fixed `Clock`)

## Test description

Two behaviours for `TicketService.create(title, description)`:
1. A valid request returns a ticket with status **NEW**, the given title/description,
   and a `createdAt` taken from the injected `Clock` (asserted with `Clock.fixed(...)`).
2. A blank title is rejected with `IllegalArgumentException`.

## 🔴 Red

**Revision:** commit `HD-2 red: failing tests for ticket creation`
Skeleton `TicketService.create()` returned `null` (no behaviour yet), so the tests
compiled and failed on **missing behaviour** — not a compile/environment error:

```
[ERROR] Tests run: 2, Failures: 2, Errors: 0, Skipped: 0 -- in edu.mcbu.helpdesk.ticket.TicketServiceTest
[ERROR] create_setsStatusNewTitleAndTimestamp:25
        Expecting actual not to be null
[ERROR] create_blankTitle_isRejected:34
        Expecting code to raise a throwable.
```

The first test fails because `create()` returns `null` instead of a ticket; the second
because no validation exists yet. Both demonstrate behaviour that is not yet implemented.

## 🟢 Green

**Revision:** commit `HD-2 green: implement ticket creation`
`create()` now validates a non-blank title and returns a `Ticket` with status `NEW`
and `createdAt = LocalDateTime.now(clock)`:

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 -- in edu.mcbu.helpdesk.ticket.TicketServiceTest
[INFO] BUILD SUCCESS
```

## 🔧 Refactor

**Revision:** commit `HD-2 refactor: extract title validation`
Extracted the title check into a private `requireValidTitle(...)` method for readability
and reuse by later rules. Behaviour unchanged; tests stay green (2 passing).
