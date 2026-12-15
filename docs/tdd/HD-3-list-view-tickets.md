# TDD Cycle — HD-3 List and view tickets

- **Work item:** HD-3 (issue #3) — List and view tickets
- **Author:** Okay Sezer
- **Test:** `TicketPersistenceTest` (plain JUnit 5, in-memory repository)

## Test description

Persistence behaviour of `TicketService` through a `TicketRepository`:
1. `create()` persists the ticket and it receives a generated id.
2. `list()` returns all created tickets.
3. `get(id)` returns the ticket, and throws `TicketNotFoundException` for an unknown id.

## 🔴 Red

**Revision:** commit `HD-3 red: failing tests for ticket persistence, list and get`
New port `TicketRepository` + `InMemoryTicketRepository` + `TicketNotFoundException`
were added so the test compiles, but `TicketService.list()`/`get()` returned `null`
and `create()` did not save, so the behaviour was missing:

```
[ERROR] Tests run: 4, Failures: 3, Errors: 1 -- in ...TicketPersistenceTest
create_persistsTicketWithGeneratedId  -> Expecting actual not to be null (getId() == null)
list_returnsAllCreatedTickets         -> Expecting actual not to be null (list() == null)
get_byId_returnsTheTicket             -> NullPointerException (getId() == null)
get_unknownId_throwsNotFound          -> Expecting code to raise a throwable
```

## 🟢 Green

**Revision:** commit `HD-3 green: implement persistence, list and get`
`create()` now saves via the repository; `list()` returns `findAll()`; `get(id)`
returns the ticket or throws `TicketNotFoundException`:

```
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0   (HD-2 + HD-3)
[INFO] BUILD SUCCESS
```

## 🔧 Refactor

No separate refactoring was needed: the repository port was introduced during the Red
step, so the Green implementation was already small and clear. Behaviour unchanged,
all 6 ticket tests green.
