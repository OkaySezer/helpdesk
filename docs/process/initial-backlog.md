# Initial Product Backlog — IT Help Desk (Topic 4)

Ordered backlog that seeds the GitHub Projects board (*Help Desk Kanban*). Each item is small enough
for ≤ 2 days. Acceptance criteria use Given–When–Then where a rule is involved. Items
marked **(TDD core)** are business rules written test-first (Red→Green→Refactor).
Items marked **(change)** are the planned requirement change.

Lifecycle reference: `New → Assigned → In Progress → Resolved → Closed`, plus
`Resolved/Closed → Reopened → In Progress` (limited).

---

## Infrastructure / setup

### HD-1 — Project skeleton and CI pipeline  ✅ DONE
Spring Boot + Maven project, smoke test, PostgreSQL via compose, GitHub Actions CI.
- **AC:** `./mvnw verify` builds and runs tests; CI runs on every push/PR and is green;
  `GET /actuator/health` returns `UP`.

---

## Core MVP capabilities

### HD-2 — Create a ticket
As a requester, I want to open a ticket so that my IT problem is recorded.
- **AC (normal):** Given a title and description, when I submit a new ticket, then it is
  stored with status **New**, a created timestamp (from the injected `Clock`) and a unique ID.
- **AC (invalid):** Given a blank title, when I submit, then the ticket is rejected with a
  validation error and nothing is stored.

### HD-3 — List and view tickets
As a technician, I want to list and open tickets so that I can see incoming work.
- **AC:** Given stored tickets, when I request the list, then each shows ID, title, status,
  priority and assignee; when I open one by ID, then its full details are returned; an
  unknown ID returns a not-found result.

### HD-4 — Classify a ticket (category, priority)  **(TDD core)**
As a technician, I want to set category and priority so that work can be prioritized.
- **AC:** Given a ticket, when I set category (e.g. Hardware/Software/Network/Account) and
  priority (Low/Medium/High), then both are persisted; an unknown category or priority is rejected.

### HD-5 — Assign a ticket to a technician  **(TDD core)**
As a technician/lead, I want to assign a ticket so that someone owns it.
- **AC (normal):** Given a ticket in **New**, when a technician is assigned, then status
  becomes **Assigned** and the assignee is recorded.
- **AC (permission):** Given a non-technician actor, when they attempt to assign, then the
  action is rejected and the ticket is unchanged.

### HD-6 — Status transitions / lifecycle  **(TDD core)**
As the system, I enforce the ticket lifecycle so that only valid transitions occur.
- **AC (valid):** Given **Assigned**, when work starts, then status becomes **In Progress**.
- **AC (invalid):** Given **Closed**, when a direct move to **In Progress** is attempted,
  then it is rejected and the status stays **Closed**.

### HD-11 — Basic service dashboard
As an IT supervisor, I want a dashboard so that I can see service health at a glance.
- **AC:** Given stored tickets, when I open the dashboard, then it shows counts by status
  and by priority, and the number of open tickets past their SLA deadline.

---

## Business rules (TDD core)

### HD-7 — Transition permissions  **(TDD core)**
Who may move a ticket to which state.
- **AC:** Given a requester, when they attempt to mark a ticket **Resolved**, then it is
  rejected (only an assigned technician may resolve). Given the assigned technician, when
  they resolve, then it is allowed.

### HD-8 — Resolution requires a resolution note  **(TDD core)**
A ticket cannot become **Resolved** without a resolution note.
- **AC:** Given a ticket in **In Progress**, when resolve is attempted with an empty note,
  then it is rejected and the status is unchanged. Given a non-empty note, when resolve is
  attempted by the technician, then status becomes **Resolved** and the note is stored.

### HD-9 — Reopening limit  **(TDD core)**
A closed ticket can be reopened at most **N** times (default N = 2 — *assumption, to confirm with the simulated client; logged in HD-17 elicitation*).
- **AC (within limit):** Given a **Closed** ticket reopened fewer than N times, when it is
  reopened, then status becomes **Reopened** (→ In Progress) and the reopen counter increments.
- **AC (at limit):** Given a ticket already reopened N times, when reopen is attempted, then
  it is rejected and the ticket stays **Closed**.

### HD-10 — SLA first-response deadline  **(TDD core, controlled clock)**
High-priority tickets must get a first response within X hours (default X = 4 — *assumption, to confirm with the simulated client; logged in HD-17 elicitation*).
- **AC (boundary):** Given a High-priority ticket created at a fixed clock time, when exactly
  X hours pass with no first response, then it is flagged as **SLA breached**; at X hours
  minus one minute it is **not** breached. (Use `Clock.fixed(...)` in tests.)

---

## Requirement change (planned)

### HD-12 — Priority-based escalation policy  **(change, TDD core)**
Overdue high-priority tickets escalate to a supervisor. Tracked as a requirement change:
change log → revised acceptance criteria → revised tests → implementation → regression.
- **AC:** Given a High-priority ticket past its SLA deadline (controlled clock), when the
  escalation check runs, then the ticket is marked **Escalated** and attributed to a
  supervisor; a within-deadline ticket is not escalated.

---

## Documentation / process items (parallel, everyone contributes)

- **HD-13** — SRS draft (requirements table: 6 user / 12 system / 4 measurable NFR).
- **HD-14** — UML: use case, class, 2 sequence (one failure path), state (ticket).
- **HD-15** — Risk register, change log, defect log skeletons.
- **HD-16** — Requirement → test traceability table.
- **HD-17** — Elicitation evidence (simulated-client interview + document analysis).

> Note: Each item ID `HD-<n>` is tracked as GitHub issue **#n** on the *Help Desk Kanban*
> board; the issues were created in this order so the numbers line up (HD-1 = #1, HD-2 = #2, …).
