# BrokerX milestones

[Back to BrokerX](../../README.md) · [Architecture evolution](evolution.md) · [Settlement and recovery](settlement.md)

The LOG430 project explored three architectures. The final course snapshot still settled trades over HTTP. The Kafka implementation followed during portfolio development.

| Milestone | Source | What changed |
| --- | --- | --- |
| 1 · Monolithic MVP | `course/phase-1` | One Spring Boot application handled registration, login and virtual deposits through server-rendered pages. |
| 2 · REST services | `course/phase-2` | A React client and gateway connected Auth, Wallet, Orders and Matching. A fill required calls across service boundaries. |
| 3 · Event-driven design | `course/phase-3` | Matching rules evolved and Market and Notification scaffolds appeared. Matching still called Wallet and Orders directly. |
| Portfolio · Kafka settlement | [Settlement](settlement.md) | Two transactional outboxes connected the three settlement services. Traders received execution reports through authenticated long polling. |
| Portfolio · Compensation | [ADR 008](../adr/adr008.md) | A rejected settlement now voids the match, cancels open remainders and notifies both traders. |

## Verification scope

The first three revisions are source checkpoints. Their Java production sources compiled with JDK 21 and Maven 3.9.9 using isolated copies of the original POMs and Java files. The check covered the monolith in phase 1 and the gateway plus four domain services in phases 2 and 3. It excluded the scaffolds, frontend, runtime configuration, deployment workflows and tests. Use the current branch for the [runnable demo](../../README.md#run-locally).

Inspect a source checkpoint with `git show course/phase-3`. The archived phase 3 Spotless workflow found formatting violations in the four domain services. The current branch has its own checks.
