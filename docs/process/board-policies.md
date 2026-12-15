# Kanban Board Policies

Primary method: **Kanban** (team of 3). This file defines the workflow, entry/exit
policies, WIP limits and the flow metrics we track. The live board is a **GitHub
Projects** board (*Help Desk Kanban*); this document is the versioned, reviewable
copy of its policies.

## Workflow (columns)

`Backlog → Ready → In Progress → Review → Done`

- **Backlog** — every known work item; unrefined, unordered below the top.
- **Ready** — refined and pullable (see entry policy). Ordered by priority.
- **In Progress** — actively being worked (branch opened).
- **Review** — a pull request is open and waiting for peer review.
- **Done** — the change has reached `main` and the Definition of Done is met.

> **Stacked PRs:** some PRs target another feature branch instead of `main` (e.g. #21 →
> `HD-2-create-ticket`). Merging a stacked PR into its base branch does **not** move the
> card to Done — only reaching `main` does. Cycle time is counted to the moment the change
> lands on `main`.

A work item represents one small, independently mergeable change (a requirement,
rule, or fix), identified by its item ID `HD-<n>`, tracked as GitHub issue #n.

## WIP limits

| Column | Limit | Rationale |
|---|---|---|
| In Progress | **3** (1 per person) | Finish work before starting new work |
| Review | **2** | If Review is full, review before pulling new work |

**Breach policy:** a WIP breach is allowed only when explicitly recorded — note the
item, the date and the reason on the card and in the sync notes. Prefer swarming on
Review items over exceeding the limit.

### Recorded WIP breaches

| Date | Column | Limit | Actual | Items | Reason & action |
|---|---|---|---|---|---|
| 2026-12-15 | Review | 2 | 6 (peak) | HD-18 (#19), HD-2 (#20), HD-3 (#21), HD-4 (#22), HD-6 (#23), HD-7 (#24) | HD-3 and HD-4 were opened on top of HD-2 while both teammates' collaborator invitations were still pending, so nothing could be reviewed or merged. After the reviews arrived, approved PRs still waited for a merge while the stack kept growing (HD-6, HD-7). **Action:** merge in order (#19, #20 → #21 → #22), then retarget, review and merge #23 and #24. |
| 2026-12-15 | In Progress (entry rule) | Review ≤ 2 before pulling | Review at 5–6 | HD-7, HD-8 | Both items were pulled into In Progress while Review was already over its limit (HD-7 at 21:26, HD-8 at 21:41, +03:00), against the rule "if Review is full, review before pulling new work". **Action:** HD-8 was moved back to Ready at 21:49; its Red commit `f386483` stays on branch `HD-8-resolution-note` and no further work is done on it until Review is at or below 2. |

## Entry / exit policies

- **Ready (entry):** item has an ID, a clear statement, acceptance criteria, and is
  small enough to finish in ≤ 2 days.
- **In Progress (entry):** pulled by one person, branch `HD-<n>-short-desc` created.
- **Review (entry):** PR opened, CI triggered, description links the item ID.
- **Done (exit) = Definition of Done:** acceptance criteria met · relevant tests
  passing · reviewed by another member · CI green · required docs updated · no
  unresolved critical defect.
- **Blocked:** add the **`blocked`** label to the issue (GitHub Projects has no built-in
  blocked flag) plus a comment with the reason and date; raise it at the next sync. Blocked
  time is measured from that label to its removal.

## Flow metrics (what we track)

- **WIP** — number of items in In Progress + Review at a point in time.
- **Throughput** — items reaching Done per week.
- **Cycle time** — measured **from the moment an item enters In Progress** to the
  moment it **enters Done**. (Time spent in Backlog/Ready is *not* counted.)
- **Work item age** — for items still in progress, time since they entered In Progress.

We read throughput and WIP from the board's **Insights** charts in GitHub Projects. The
Insights charts do not show when a card entered **In Progress**, so for cycle time and work
item age we take that moment from the issue's timeline (its project status-change events) or,
when a card was moved late, from the first commit on its `HD-<n>` branch; the Done moment is
the merge to `main`. We analyze at least one observed bottleneck and record the action taken.

## Cadence

Two short syncs per week (~15 min): review the board, discuss blocked items, record
metrics and any improvement action. Brief notes are kept in `docs/process/sync-notes/`.
