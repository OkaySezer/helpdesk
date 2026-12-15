# TDD Cycle — HD-4 Classify a ticket (category, priority)

- **Work item:** HD-4 (issue #4) — Classify a ticket
- **Author:** Okay Sezer
- **Test:** `TicketClassificationTest` (plain JUnit 5, in-memory repository)

## Test description

`TicketService.classify(id, category, priority)`:
1. sets the category and priority on the ticket (verified by reloading it);
2. rejects a null category with `IllegalArgumentException`;
3. rejects a null priority with `IllegalArgumentException`;
4. throws `TicketNotFoundException` when the ticket id is unknown.

## 🔴 Red

**Revision:** commit `HD-4 red: failing tests for ticket classification`
`TicketCategory`/`TicketPriority` enums and `category`/`priority` fields were added so
the test compiles, but `classify()` returned `null` (no behaviour):

```
[ERROR] Tests run: 4, Failures: 4 -- in ...TicketClassificationTest
classify_setsCategoryAndPriority   -> category is null, expected HARDWARE
classify_nullCategory_isRejected   -> Expecting code to raise a throwable
classify_nullPriority_isRejected   -> Expecting code to raise a throwable
classify_unknownTicket_throwsNotFound -> Expecting code to raise a throwable
```

## 🟢 Green

**Revision:** commit `HD-4 green: implement ticket classification`
`classify()` validates non-null category and priority, loads the ticket (reusing
`get()`, which throws `TicketNotFoundException` for an unknown id), sets both fields
and saves:

```
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0   (HD-2 + HD-3 + HD-4)
[INFO] BUILD SUCCESS
```

## 🔧 Refactor

No separate refactoring needed: `classify()` reuses the existing `get()` for the
unknown-ticket rule, so there was no duplication to remove. All 10 ticket tests green.
