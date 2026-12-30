# BrokerX documentation

Start with the [local demo](../README.md), then use the [requirements matrix](requirements.md) to distinguish implemented behavior from the original goals.

| Question | Reference |
| --- | --- |
| Where is the current architecture documented? | [arc42](arc42/README.md) and [4+1 views](4plus1/README.md) |
| What changed since the course? | [Verified milestones](architecture/milestones.md) |
| What can I demonstrate? | [Partial fill and cancellation](demo/README.md) |
| How does an order move between services? | [Architecture evolution and failure scenario](architecture/evolution.md) |
| How does settlement recover after refusal? | [Kafka flow and compensation test](architecture/settlement.md) |
| Which decisions still apply? | [Decision register](adr/README.md) |
| How do I verify a fresh installation? | [Local smoke test](../scripts/smoke.py) |
| What runs together? | [Base stack](../docker-compose.yml) and [Kafka overlay](../compose.events.yml) |

## Original design material

The French course documents record designs from different milestones. Their proposed market feed, notification service, Kafka topology and school VM deployment are historical context. Use the current Compose file for deployment and the requirements matrix for feature coverage.

- [Phase 2 arc42 archive](arc42/arc42.md) and [original PDF](arc42/arc42.pdf)
- [Bounded contexts](ddd/bounded-contexts.png) and [domain model](ddd/domain-model.png)
- [Database model](persistence/database-er-diagram.png)
