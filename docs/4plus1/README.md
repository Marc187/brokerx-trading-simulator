# BrokerX · 4+1 views

[Documentation](../README.md) · [arc42](../arc42/README.md) · [Milestones](../architecture/milestones.md)

## Logical view

An account owns a wallet, positions and orders. Each trade refers to one buy and one sell order. A single order can participate in multiple trades. The order book tracks available liquidity while customer history tracks settled quantities.

| Entity | Owner | Key or invariant |
| --- | --- | --- |
| Account | Auth | The JWT subject identifies the signed-in account. |
| Wallet and positions | Wallet | A successful fill changes both traders' cash and shares in one transaction. |
| Order | Orders | The client order ID is scoped to the account. |
| Working order and trade | Matching | A match consumes liquidity. The trade ID survives settlement or refusal. |
| Execution notification | Orders | One receipt per trade and side. The API scopes the feed to the authenticated account. |

## Development view

The [React client](../../frontend/src/) talks to the [gateway](../../services/api-gateway/). Each Spring service owns its schema migrations, application logic, adapters and tests. Follow these boundaries when tracing a fill.

| Module | Entry point | Responsibility |
| --- | --- | --- |
| [Auth](../../services/auth-service/) | Registration and login | Verify email and issue tokens. |
| [Orders](../../services/order-service/src/main/java/com/brokerx/orderservice/application/OrderServiceAdapter.java) | Order request | Validate the instruction, save it and call Matching. |
| [Matching](../../services/matching-service/src/main/java/com/brokerx/matchingservice/application/MatchingServiceAdapter.java) | Matching request | Select eligible resting orders, update quantities and record trades. |
| [Wallet](../../services/wallet-service/src/main/java/com/brokerx/walletservice/application/WalletServiceAdapter.java) | Fill command | Check both accounts and update their balances and positions. |

## Process view

The [order sequence](order-flow.md) shows pre-trade rejection, submission, cancellation and the HTTP baseline. The [Kafka sequence](../architecture/settlement.md) begins at the match and includes refusal compensation. [ADR 008](../adr/adr008.md) maps topics to database writes and duplicate handling.

## Deployment view

[Open the current Docker deployment diagram](deployment-view/current.svg) for networks, ports, instance counts and database ownership.

```mermaid
flowchart LR
    Browser -->|4000| UI[React]
    Browser -->|8080| G[Gateway]
    G -->|5000| N[NGINX]
    N --> A[Auth]
    N --> W[Wallet]
    N --> O[Orders]
    A -->|Create wallet| G
    O -->|Pre-trade checks| G
    O -->|Submit or cancel| M[Matching]
    M -->|Order status| O
    A --> AD[(Auth DB)]
    O --> OD[(Order DB)]
    W --> WD[(Wallet DB)]
    M --> MD[(Matching DB)]
    A -->|SMTP| Mail[Mailpit]
    M -. Matched .-> K[Kafka]
    K -. Trade .-> W
    W -. Outcome .-> K
    K -. Outcome .-> O
    K -. Refusal .-> M
```

Dotted edges require the [Kafka overlay](../../compose.events.yml). The [base stack](../../docker-compose.yml) uses direct HTTP calls from Matching to Wallet and Orders for fills. Both modes keep domain services and PostgreSQL on the internal network. The browser reaches the API through the gateway. Mailpit exposes the local inbox on 8025. Prometheus on 9090 scrapes the gateway and domain services. Grafana on 3000 reads Prometheus. Host ports bind to loopback.

## Scenarios · the +1

[Functional coverage](../requirements.md) maps all eight course scenarios. Follow the [partial fill](../demo/README.md) across views. A seller offers two shares, the buyer requests five and cancels the remaining three. The trade remains settled and cash falls by $360. The [shortage scenario](../../scripts/compensation.py) removes inventory after validation and verifies zero transfer instead.

## Historical diagrams

The [logical](logical-view/), [development](development-view/), [process](process-view/), [deployment](deployment-view/) and [scenario](scenarios/) folders preserve course diagrams. They include the school VM and proposed services. Wallet now provides simulated quotes and Orders delivers notifications.
