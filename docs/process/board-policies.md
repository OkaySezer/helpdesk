# Kanban Board Policies

Primary method: **Kanban** (team of 3). This file defines the workflow, entry/exit
policies, WIP limits and the flow metrics we track. The live board is in Jira
(project key **HD**); this document is the versioned, reviewable copy of its policies.

## Workflow (columns)

`Backlog → Ready → In Progress → Review → Done`

- **Backlog** — every known work item; unrefined, unordered below the top.
- **Ready** — refined and pullable (see entry policy). Ordered by priority.
- **In Progress** — actively being worked (branch opened).
- **Review** — a pull request is open and waiting for peer review.
- **Done** — merged to `main`, Definition of Done met.

A work item represents one small, independently mergeable change (a requirement,
rule, or fix), identified by its Jira ID `HD-<n>`.

## WIP limits

| Column | Limit | Rationale |
|---|---|---|
| In Progress | **3** (1 per person) | Finish work before starting new work |
| Review | **2** | If Review is full, review before pulling new work |

**Breach policy:** a WIP breach is allowed only when explicitly recorded — note the
item, the date and the reason on the card and in the sync notes. Prefer swarming on
Review items over exceeding the limit.

## Entry / exit policies

- **Ready (entry):** item has an ID, a clear statement, acceptance criteria, and is
  small enough to finish in ≤ 2 days.
- **In Progress (entry):** pulled by one person, branch `HD-<n>-short-desc` created.
- **Review (entry):** PR opened, CI triggered, description links the item ID.
- **Done (exit) = Definition of Done:** acceptance criteria met · relevant tests
  passing · reviewed by another member · CI green · required docs updated · no
  unresolved critical defect.
- **Blocked:** flag the card with reason and date; raise it at the next sync.

## Flow metrics (what we track)

- **WIP** — number of items in In Progress + Review at a point in time.
- **Throughput** — items reaching Done per week.
- **Cycle time** — measured **from the moment an item enters In Progress** to the
  moment it **enters Done**. (Time spent in Backlog/Ready is *not* counted.)
- **Work item age** — for items still in progress, time since they entered In Progress.

Jira reports used: **Control Chart** (cycle time), **Cumulative Flow Diagram** (WIP
and bottlenecks), **Throughput/Velocity** (items done per period). We analyze at
least one observed bottleneck and record the action taken.

## Cadence

Two short syncs per week (~15 min): review the board, discuss blocked items, record
metrics and any improvement action. Brief notes are kept in `docs/process/sync-notes/`.
