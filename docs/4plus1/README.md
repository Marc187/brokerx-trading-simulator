# 4+1 views

[Current order flow](order-flow.md) covers matching, settlement, retries and lost responses.

[Documentation](../README.md) · [Current runtime](../architecture/evolution.md)

These PlantUML sources and their exported images capture the original course design. Some views include proposed components. Use the following guide to read them against today's demo.

| View | Original artifacts | Current interpretation |
| --- | --- | --- |
| Logical | [Domain classes](logical-view/) | Auth, Wallet, Orders and Matching own their data. Wallet also serves instrument snapshots. |
| Development | [Packages and components](development-view/) | The four domain services and the gateway run in Compose. Market and Notification are placeholders. |
| Process | [Activities and sequences](process-view/) | Follow the [REST order sequence](../architecture/evolution.md) for live matching. Kafka sequences depict a target. |
| Deployment | [Deployment diagram](deployment-view/deployment-diagram.png) | The school VM hosted a runner during the course. The local demo uses [Compose](../../docker-compose.yml). |
| Scenarios | [Use case diagram](scenarios/use-case-diagram.png) | Consult [coverage by use case](../requirements.md) before using a scenario as a demo. |
