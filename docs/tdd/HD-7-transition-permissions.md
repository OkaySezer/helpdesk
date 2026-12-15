# TDD Cycle — HD-7 Transition permissions

- **Work item:** HD-7 (issue #7) — Transition permissions
- **Author:** Cemil Koca
- **Test:** `TicketTransitionPermissionTest` (plain JUnit 5, in-memory repository, synthetic users)
- **Builds on:** HD-6 lifecycle (`TicketStatus.canTransitionTo`, PR #23)

## Test description

`TicketService.transition(id, target, actor)` for a ticket opened by `alice` (requester) and
assigned to `tom` (technician); other actors are `bob` (requester), `tina` (technician) and
`sam` (supervisor):

1. **Resolve (issue #7 AC):** a requester cannot resolve their own ticket; the assigned
   technician can; another technician and a supervisor cannot.
2. **Assign:** a requester cannot assign; any technician or a supervisor can.
3. **Start / resume work:** only the assigned technician may move Assigned or Reopened → In Progress.
4. **Close / reopen:** the ticket's own requester or a supervisor may; the technician and
   another requester may not.
5. **Ordering:** the lifecycle is checked before permissions (Closed → In Progress by the
   assigned technician is an `InvalidTransitionException`, not a permission error).
6. **Input:** a null actor is rejected with `IllegalArgumentException`.

Every rejected move must also leave the status unchanged.

## Requirement interpretation (assumptions to confirm)

Issue #7's AC only defines the resolve rule. The rest of the table is our interpretation,
recorded here so it can be reviewed and confirmed with the simulated client:

- A technician may **not** close a ticket: closing means the requester accepts the fix, or a
  supervisor closes it administratively.
- A supervisor may **not** resolve: the AC says *"only the assigned technician may resolve"*,
  applied literally.
- Requester/assignee are identified by username on the ticket; assignment itself (setting
  the assignee) is HD-5.

## 🔴 Red

**Revision:** `8247886` — `HD-7 red: failing tests for transition permissions`
`Role`, `Actor`, `TransitionNotPermittedException` and `requester`/`assignee` fields on
`Ticket` were added so the test compiles; `transition(id, target, actor)` ignored the actor:

```
[ERROR] Tests run: 14, Failures: 9, Errors: 0, Skipped: 0 -- in ...TicketTransitionPermissionTest
requester_cannotResolveOwnTicket                  -> Expecting code to raise a throwable
otherTechnician_cannotResolveSomeoneElsesTicket   -> Expecting code to raise a throwable
supervisor_cannotResolve                          -> Expecting code to raise a throwable
requester_cannotAssign                            -> Expecting code to raise a throwable
onlyAssignedTechnician_canStartWork               -> Expecting code to raise a throwable
onlyAssignedTechnician_canResumeReopenedTicket    -> Expecting code to raise a throwable
technicianOrOtherRequester_cannotClose            -> Expecting code to raise a throwable
technicianOrOtherRequester_cannotReopen           -> Expecting code to raise a throwable
nullActor_isRejected                              -> Expecting code to raise a throwable
```

**Why this is missing behaviour:** every failure is an assertion that a forbidden move must
throw, and the stub let every actor through. No compile or environment error occurred.
The 5 tests that already passed (allowed moves and lifecycle-first ordering) are expected to
pass against a permit-everything stub; they guard against the Green step over-restricting.

## 🟢 Green

**Revision:** `d385129` — `HD-7 green: enforce transition permissions`
`transition(id, target, actor)` rejects a null actor/target, checks the lifecycle first, then
a permission `switch` on the target status, and only then moves and saves the ticket:

```
[INFO] Tests run: 44, Failures: 0, Errors: 0, Skipped: 2   (HD-2/3/4/6/7; 2 Testcontainers tests skipped, no Docker)
[INFO] BUILD SUCCESS
```

## 🔧 Refactor

**Revision:** commit `HD-7 refactor: extract TransitionPolicy, close permission bypass`

- The permission rule moved out of `TicketService` into `TransitionPolicy`, a plain domain
  class with named predicates (`isAssignedTechnician`, `isOwnRequester`, ...), per CLAUDE.md §3.
  It can be reused for other actor-dependent rules (e.g. who may classify, raised on #22).
- The HD-6 `transition(id, target)` overload, which skips the permission check, is now
  package-private, so code outside the `ticket` package can only use the permission-checked
  method. HD-6 tests (same package) keep using it.
- Shared steps extracted into `requireTarget()` and `move()`.

No behaviour change: 44 tests run, 0 failures, 2 skipped.
