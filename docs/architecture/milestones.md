# BrokerX milestones

[Back to BrokerX](../../README.md) · [Architecture evolution](evolution.md) · [Settlement and recovery](settlement.md)

The LOG430 project explored three architectures. The final course snapshot still settled trades over HTTP. The Kafka implementation followed during portfolio development.

| Milestone | Source | What changed |
| --- | --- | --- |
| 1 · Monolithic MVP | [course/phase-1](https://github.com/Marc187/brokerx/tree/f5864fc0e8bd48b80c7c1fe5e90da109ec8fafd5) | One Spring Boot application handled registration, login and virtual deposits through server-rendered pages. |
| 2 · REST services | [course/phase-2](https://github.com/Marc187/brokerx/tree/1fffe863a858193fb042ed103c14e51834d7cc3b) | A React client and gateway connected Auth, Wallet, Orders and Matching. A fill required calls across service boundaries. |
| 3 · Event-driven design | [course/phase-3](https://github.com/Marc187/brokerx/tree/aea69c4cc457f3d7ab0eb54e8a742a29b1c2b823) | Matching rules evolved and Market and Notification scaffolds appeared. Matching still called Wallet and Orders directly. |
| Portfolio · Kafka settlement | [e1de8cc](https://github.com/Marc187/brokerx/commit/e1de8cc941ebf9c81d2263af694783d88efd9683) | Two transactional outboxes connected the three settlement services. Traders received execution reports through authenticated long polling. |
| Portfolio · Compensation | [158d42b](https://github.com/Marc187/brokerx/commit/158d42b25724b7fc7e188762bf9c9b8b5d912979) | A rejected settlement now voids the match, cancels open remainders and notifies both traders. |

## Verification scope

The first three revisions are source checkpoints. Their Java production sources compiled with JDK 21 and Maven 3.9.9 using isolated copies of the original POMs and Java files. The check covered the monolith in phase 1 and the gateway plus four domain services in phases 2 and 3. It excluded the scaffolds, frontend, runtime configuration, deployment workflows and tests. Use the current branch for the [runnable demo](../../README.md#run-locally).
