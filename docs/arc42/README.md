# BrokerX architecture · arc42

[Documentation](../README.md) · [4+1 views](../4plus1/README.md) · [Course archive](arc42.md)

## 1. Goals

A trader needs to know what filled, what remains open and whether cash changed. BrokerX demonstrates repeatable outcomes, observable failures and the trade-offs of synchronous and event-driven settlement. The [coverage matrix](../requirements.md) separates demonstrated behavior from course targets.

## 2. Constraints

Java 21 services, a React client and PostgreSQL 16 run under Docker Compose. Local fixtures supply fictional accounts and starting inventory. There is no external exchange or movement of real money. Keep secrets in local configuration and isolate failure tests from other users.

## 3. Context

The browser loads React on port 4000 and calls the gateway on 8080. Auth sends verification links to Mailpit. Wallet generates simulated prices for charts. An eligible resting order supplies the actual execution price. Operators inspect Prometheus and Grafana.

## 4. Strategy

Both modes accept and cancel orders over HTTP. The [base stack](../../docker-compose.yml) also uses HTTP for fills. The [event overlay](../../compose.events.yml) switches Matching, Wallet and Orders together. It adds durable publication after a match. Each database transaction has one owner. The trade-off is a period when the order book and customer history disagree.

## 5. Building blocks

| Owner | Authoritative facts | Schema migrations |
| --- | --- | --- |
| [Auth](../../services/auth-service/) | Registration, email verification and sign-in | [Auth DB](../../services/auth-service/src/main/resources/db/migration/) |
| [Wallet](../../services/wallet-service/) | Cash, inventory, instruments and settlement decisions | [Wallet DB](../../services/wallet-service/src/main/resources/db/migration/) |
| [Orders](../../services/order-service/) | Customer instructions, remaining quantities and execution receipts | [Orders DB](../../services/order-service/src/main/resources/db/migration/) |
| [Matching](../../services/matching-service/) | Eligible liquidity, matched quantities and voided trades | [Matching DB](../../services/matching-service/src/main/resources/db/migration/) |

## 6. Runtime

1. Orders checks the account, client order ID and pre-trade rules, then saves an eligible order before calling Matching. A receipt can precede settlement.
2. Matching locks eligible resting orders and trades at their limit prices. A partial fill can leave an open remainder. [HTTP sequence and cancellation](../4plus1/order-flow.md)
3. In Kafka mode the trade and outbound event commit together. Wallet applies both sides or records a refusal. Orders persists customer receipts. Matching voids refused trades. [Sequence and failure tests](../architecture/settlement.md)

## 7. Deployment

The [deployment view](../4plus1/README.md#deployment-view) maps ports and network boundaries. Four database volumes persist between starts. Kafka adds a fifth volume. Drain pending messages before switching modes. The [Docker workflow](../../.github/workflows/docker-smoke.yml) validates an isolated stack on a GitHub-hosted runner. The university VM belongs to the course history.

## 8. Cross-cutting concepts

- **Access.** [Gateway rules](../../services/api-gateway/src/main/java/com/brokerx/apigateway/config/SecurityConfig.java) allow public registration and login. Trading operations require authentication. Public callers cannot apply fills, set order status or submit execution reports through the gateway.
- **Identity.** The client supplies a client order ID scoped to the account. Orders assigns the order ID. Matching assigns a distinct trade ID per fill. A separate cursor identifies each notification.
- **Visibility.** [Prometheus](../../infrastructure/prometheus/prometheus.yml) scrapes the gateway and four domain services. [Grafana](../../infrastructure/grafana/signals.json) shows request latency, traffic, errors, process CPU and pending match publications. HTTP latency excludes later asynchronous settlement.

## 9. Decisions

The [decision register](../adr/README.md) distinguishes course proposals from implemented behavior. [ADR 008](../adr/adr008.md) explains the cancellation policy after a refusal.

## 10. Quality scenarios

| Stimulus | Observable result | Evidence |
| --- | --- | --- |
| Request five shares against two, then cancel | Two shares transfer, three cancel and cash falls by $360 | [Demo](../../scripts/demo.py) |
| Stop Kafka before a crossing buy | Settlement waits and completes after restart | [Outage test](../../scripts/settlement.py) with `--outage --notifications` |
| Inventory disappears after validation | No transfer, two refusal receipts, trade voided | [Shortage test](../../scripts/compensation.py) |
| A relay delivers the same trade twice | One transfer, one receipt per side | [Wallet tests](../../services/wallet-service/src/test/java/com/brokerx/walletservice/SettlementEventsTest.java) and [ledger tests](../../services/order-service/src/test/java/com/brokerx/orderservice/ExecutionLedgerTest.java) |

For setup and project names follow the [test instructions](../architecture/settlement.md). The outage test stops and starts the selected project's broker.

## 11. Risks

Submission can fail after Orders commits but before Matching confirms acceptance. Selection can skip locked orders. Inventory can change before settlement. A single broker, growing SQL outbox history and blocking retries limit resilience. The [performance measurements](../architecture/settlement.md) describe particular workloads.

## 12. Glossary

- **Resting order** — a working order offering liquidity at a limit price.
- **Match** — a pair of compatible orders and a proposed quantity and price.
- **Settlement** — the wallet transaction moving cash and shares between accounts.
- **Compensation** — a later action that voids a refused match and cancels open remainders.
- **Outbox** — a local table holding messages for a relay to publish after commit.
