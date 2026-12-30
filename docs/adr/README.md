# Architecture decision register

[Documentation](../README.md) · [Runtime sequence](../architecture/evolution.md)

The original decisions below are in French. The status notes describe the current demo. A partial decision has some implementation evidence but still requires work or validation.

| Decision | Status | Scope |
| --- | --- | --- |
| [001 · Ports and adapters](adr001.md) | Adopted | Domain services separate business logic from HTTP and persistence adapters. |
| [002 · PostgreSQL and JPA](adr002.md) | Adopted | Each active domain service owns a PostgreSQL database. Transactions are local to that database. |
| [003 · Error handling and versioning](adr003.md) | Partial | The gateway exposes a versioned API. Uniform error responses across services still need verification. |
| [004 · API gateway](adr004.md) | Adopted | Spring Cloud Gateway routes /api/v1 requests through NGINX to the domain services. |
| [005 · Transaction integrity and audit](adr005.md) | Partial | Order entry checks client order IDs. End-to-end settlement deduplication and an immutable audit trail remain open. |
| [006 · Load balancing and caching](adr006.md) | Partial | NGINX routes traffic and Wallet caches the instrument list. A multi-replica performance gain requires a controlled benchmark. |
| [007 · Kafka choreography](adr007.md) | Partial | The [Kafka overlay](../architecture/settlement.md) implements settlement, refusal compensation and two transactional outboxes. Submission still uses HTTP. |
