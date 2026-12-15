# AI Assistance Log

| Date | Member | Tool | Purpose | Output adopted | Verification / corrections |
|---|---|---|---|---|---|
| 2026-11-27 | Okay Sezer | Claude | Project skeleton (pom.xml, Maven wrapper, smoke test, compose.yaml) and CLAUDE.md team notes derived from the course guide | Initial repository skeleton | Verified: `mvnw test` BUILD SUCCESS on 2026-11-27 (2 Testcontainers tests skipped, Docker not installed) |
| 2026-12-15 | Cemil Koca | Claude Code | HD-6 lifecycle: test-first cycle (TicketLifecycleTest, transition(), TicketStatus lifecycle table) and TDD evidence doc | Tests, implementation and docs/tdd/HD-6-status-lifecycle.md | Red run observed failing on missing behaviour (17/18); Green and Refactor verified with `mvnw test` BUILD SUCCESS (30 run, 2 skipped, no Docker) |
