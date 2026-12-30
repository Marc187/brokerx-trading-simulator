# From a monolith to distributed order execution

[Back to BrokerX](../../README.md)

BrokerX began with one application and evolved around a single question. What guarantees can a customer expect after pressing **Submit order**?

## 1. Monolithic prototype

The first version grouped registration, authentication and virtual deposits in one Spring application. Domain rules were separated from persistence and HTTP through ports and adapters. A single database transaction could cover changes owned by that application. Deployment was simple, but changing one feature meant releasing the whole application.

## 2. HTTP baseline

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

- [Order placement](../../services/order-service/src/main/java/com/brokerx/orderservice/application/OrderServiceAdapter.java) checks for an existing client order ID within an account before saving an order. A conditional database insert closes the race between lookup and dispatch. [Concurrent placement tests](../../services/order-service/src/test/java/com/brokerx/orderservice/ConcurrentPlacementTest.java) check this boundary.
- [The HTTP adapter](../../services/order-service/src/main/java/com/brokerx/orderservice/adapters/out/MatchingServiceAdapter.java) waits for Matching to respond. The service does not queue failed submissions for automatic retry.
- [The matching loop](../../services/matching-service/src/main/java/com/brokerx/matchingservice/application/MatchingServiceAdapter.java) executes at the resting order's price. Queries prioritize price and then creation time. PostgreSQL's `SKIP LOCKED` can bypass a better-priced locked row under contention, so strict global ordering is unproven.
- A market order with DAY validity is rejected. Immediate-or-cancel cancels the unfilled remainder. The fill-or-kill precheck considers a single resting order, so several smaller orders cannot jointly satisfy that precheck.

### Lost response in the HTTP baseline

Suppose Wallet commits a fill, then the connection fails before Matching receives the response. Rolling back Matching's local transaction cannot reverse the committed wallet change. Orders now returns HTTP 502 with the saved order ID if the matching request fails. It leaves the recorded state untouched because an execution report might already have arrived. [See the current order flow](../4plus1/order-flow.md). A timeout leaves the outcome uncertain, and replaying the request blindly could apply the same fill twice.

## 3. Event-driven settlement

The [UC-07 Kafka overlay](settlement.md) changes the boundary after a match. Submission to Matching remains synchronous. The trade and its outbound message commit together. A second local transaction in Wallet deduplicates by trade ID, moves cash and shares and queues the settlement. Orders consumes that outcome to update both sides and create notification receipts.

A rejected settlement triggers compensating actions in Matching and Orders. A canceled order can still receive an earlier valid fill. The rejected trade moves no money or shares. Inventory reservations and a durable queue for unmatched submissions remain open work.
