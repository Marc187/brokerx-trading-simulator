# BrokerX requirements and coverage

[Documentation](README.md) · [Architecture evolution](architecture/evolution.md) · [Run locally](../README.md)

BrokerX simulates retail trading in a closed market. A customer registers, deposits virtual cash and submits an order. A trade requires an eligible counterparty. A displayed quote alone cannot fill an order. No real funds, identity provider or external exchange are involved.

## Functional scope

The linked French scenarios describe the original course requirements. Priorities follow the [MVP prioritization](ddd/UC/MoSCoW.md). Coverage includes the HTTP baseline and the Kafka settlement overlay. API paths below share the prefix `/api/v1`.

| Scenario | Priority | Coverage | Behavior to check |
| --- | --- | --- | --- |
| [UC-01 · Registration](ddd/UC/UC01.md) | Must | Partial | Register, then confirm the emailed link through Mailpit. This verifies access to an inbox. Full identity checks are outside the demo. |
| [UC-02 · Authentication](ddd/UC/UC02.md) | Must | Partial | A verified account signs in through `POST /auth/login` and receives a JWT. The optional second factor remains open. |
| [UC-03 · Virtual deposit](ddd/UC/UC03.md) | Must | Available | Deposit 1,000 into a new wallet through `POST /wallets/deposit`. Check that `GET /wallets/me` returns a balance of 1,000. |
| [UC-04 · Market subscription](ddd/UC/UC04.md) | Could | Partial | The Market page polls simulated quotes every five seconds with ten minutes of history. Push subscriptions and order book depth remain open. |
| [UC-05 · Order entry](ddd/UC/UC05.md) | Must | Available | Submit a market or limit order via `POST /orders`. Orders checks quantity, price increments, price bands and available cash or holdings. Reject an unaffordable buy. Market orders require IOC or FOK and no limit price. |
| [UC-06 · Amend or cancel](ddd/UC/UC06.md) | Should | Partial | Owners can cancel an unfilled remainder via `DELETE /orders/{id}`. Amendments remain open. |
| [UC-07 · Internal matching](ddd/UC/UC07.md) | Must | Partial | Match compatible prices in price-time order. A partial fill leaves the remainder eligible. The [Kafka overlay](architecture/settlement.md) settles or voids trades asynchronously. Submission uses HTTP. Inventory reservations and strict priority under contention remain open. |
| [UC-08 · Execution reports](ddd/UC/UC08.md) | Could | Partial | Read updated orders through `GET /orders/me`. Execution reports update order state. The UI receives settlement and rejection receipts through authenticated long polling. |

The [current order flow](4plus1/order-flow.md) documents the response to a lost acknowledgment. The [smoke test](../scripts/smoke.py) follows UC-01, UC-02, UC-03 and UC-05 on a fresh order book. It verifies a resting order, checks ownership and repeats the cancellation. A resting order does not exercise settlement. The [matching tests](../services/matching-service/src/test/java/com/brokerx/matchingservice/) cover engine behavior and PostgreSQL selection separately.

## Quality targets

These targets summarize the project brief. Availability figures were estimates. All three rows need reproducible measurements before being presented as results.

| Stage | Order acknowledgment p95 | Throughput | Availability estimate |
| --- | ---: | ---: | ---: |
| Monolith | ≤ 500 ms | ≥ 300 orders/s | 90.0% |
| REST services | ≤ 250 ms | ≥ 800 orders/s | 95.5% |
| Event-driven design | ≤ 100 ms | ≥ 1,200 orders/s | 99.9% |

For a comparison, use the same host, data set, order mix, warm-up and measurement window. Count successful order acknowledgments separately from rejections. Measure settlement time independently. Record latency, traffic, errors and saturation from Prometheus and Grafana. Distributed traces are a future requirement.

## Integrity and failure cases

- A conditional insert allows one order per account and client order ID, including [concurrent submissions](../services/order-service/src/test/java/com/brokerx/orderservice/ConcurrentPlacementTest.java). A lost acknowledgment can still require manual reconciliation.
- A trade should debit and credit each side once. A timeout after the wallet commits leaves the caller uncertain. The current HTTP flow cannot guarantee one settlement across services. In Kafka mode the trade ID guards against duplicate processing. See [ADR 008](adr/adr008.md).
- An append-only audit trail, end-of-day snapshots, post-trade compliance checks and simulated external routing remain outside the demonstrated flow.
