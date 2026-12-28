# From a monolith to distributed order execution

[Back to BrokerX](../../README.md)

BrokerX began with one application and evolved around a single question. What guarantees can a customer expect after pressing **Submit order**?

## 1. Monolithic prototype

The first version grouped registration, authentication and virtual deposits in one Spring application. Domain rules were separated from persistence and HTTP through ports and adapters. A single database transaction could cover changes owned by that application. Deployment was simple, but changing one feature meant releasing the whole application.

## 2. REST services in the current implementation

Auth, Wallet, Orders and Matching run independently behind Spring Cloud Gateway and NGINX. Each service owns its data. Splitting Orders from Matching separates the customer's order history from the working order book. The cost is that a single fill touches three databases.

```mermaid
sequenceDiagram
    participant O as Orders
    participant M as Matching
    participant W as Wallet
    O->>O: Check client order ID and pre-trade rules
    O->>O: Save order
    O->>M: Submit for matching over HTTP
    M->>O: Update working status
    loop Each eligible resting order
        M->>M: Select counterparty and save trade
        M->>W: Apply cash and position changes
        M->>M: Update both remaining quantities
        M->>O: Report buyer and seller executions
    end
    M-->>O: Return HTTP response
```

### Reading the code

- [Order placement](../../services/order-service/src/main/java/com/brokerx/orderservice/application/OrderServiceAdapter.java) checks for an existing client order ID within an account before saving an order. A lookup alone cannot establish safety under concurrent retries.
- [The HTTP adapter](../../services/order-service/src/main/java/com/brokerx/orderservice/adapters/out/MatchingServiceAdapter.java) waits for Matching to respond. Despite the method name `enqueueForMatching`, there is no durable queue.
- [The matching loop](../../services/matching-service/src/main/java/com/brokerx/matchingservice/application/MatchingServiceAdapter.java) executes at the resting order's price. Queries prioritize price and then creation time. PostgreSQL's `SKIP LOCKED` can bypass a better-priced locked row under contention, so strict global ordering is unproven.
- A market order with DAY validity is rejected. Immediate-or-cancel cancels the unfilled remainder. The fill-or-kill precheck considers a single resting order, so several smaller orders cannot jointly satisfy that precheck.

### Failure case worth testing

Suppose Wallet commits a fill, then the connection fails before Matching receives the response. Rolling back Matching's local transaction cannot reverse the committed wallet change. Orders now returns HTTP 502 with the saved order ID if the matching request fails. It leaves the recorded state untouched because an execution report might already have arrived. [See the current order flow](../4plus1/order-flow.md). A timeout leaves the outcome uncertain, and replaying the request blindly could apply the same fill twice.

## 3. Event-driven execution as a design goal

The final course phase targeted UC-07, internal matching and execution. Earlier design documents may describe Kafka and an outbox in the present tense. These describe the proposed architecture. The current runtime has no Kafka relay or choreographed saga. Market data streaming and notification delivery are also unfinished.

A practical migration would start with the failure case above.

1. Save an accepted order and its outbound event in the same local transaction. Have a relay retry publication to Kafka.
2. Deduplicate incoming events and persist each trade with a stable identifier. Partition by instrument to coordinate the work for a symbol.
3. Make Wallet apply a given trade ID once, with the deduplication record and balance changes in one transaction. Publish the outcome for Orders and Matching to consume.
4. Define explicit recovery states for failed settlement. Test duplicate delivery, worker restarts and a crash after the wallet commit.

Compare end-to-end time from submission to settlement separately from HTTP acknowledgment latency. Record the workload, concurrency, hardware, error rate and unresolved trades for each run. Faster acknowledgment alone would say little about execution speed.
