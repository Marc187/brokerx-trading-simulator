# UC-07 · Settlement after a match

The default Compose file keeps the HTTP flow available for comparison. Add the Kafka overlay to run the asynchronous path. Use the same project name for all commands. Start from a clean demo book with no concurrent traffic.

```sh
docker compose -p brokerx-validation -f docker-compose.yml -f compose.events.yml up -d --build --wait
python scripts/settlement.py --notifications
python scripts/settlement.py --notifications --count 20 --load
python scripts/settlement.py --notifications --outage
```

Run from the repository root after creating the local environment per the README. The script creates two fictional Mailpit accounts, deposits test cash and inserts seller inventory directly into the local wallet database. The load profile uses Docker Desktop and k6. The outage check **stops and restarts the project's Kafka container**. Use a disposable stack. Test records remain in the database. Avoid switching modes with pending messages.

## Transaction boundaries

```mermaid
sequenceDiagram
  participant O as Orders
  participant M as Matching
  participant K as Kafka
  participant W as Wallet
  O->>M: HTTP submit
  M->>M: Commit trade, book and trade_outbox
  M-->>O: HTTP acknowledgement
  M->>K: brokerx.matched.v1
  K->>W: Trade keyed by tradeId
  alt Settlement accepted
  W->>W: Commit cash, shares and settlement_outbox
  W->>K: brokerx.settled.v1
  K->>O: Settled trade
  O->>O: Commit both reports and notification receipts
  else Business refusal
  W->>W: Roll back transfers and persist refusal in a new transaction
  W->>K: brokerx.rejected.v1
  K->>M: Void trade and cancel open remainders
  K->>O: Cancel both orders and record rejection receipts
  end
```

Both relays poll every 100 ms by default and mark publication after broker acknowledgement. Retrying after a lost acknowledgement may duplicate messages. Wallet claims the trade ID in its local transaction. Orders deduplicates by trade ID and side. The event carries both account and order IDs, price, quantity, symbol, both remaining quantities and trade time. Orders applies settled deltas so a late fill does not reopen a canceled order.

Authenticated clients read `GET /api/v1/orders/me/notifications?after=0&wait=0` and then long-poll with the last receipt ID and `wait=10`. The server scopes receipts to the JWT subject. The UI displays the latest execution and refreshes order history. A page reload initializes the cursor from recent history.

## Recovery and limits

- Stop Kafka before submitting a crossing buy. The script checks that the order remains unsettled, starts Kafka in a finally block, then waits for both fills. A local run recovered in about 52 seconds including container shutdown and startup. Both final cash balances were correct with one notification per side.
- Inspect `brokerx_outbox_pending` in Grafana for unacknowledged matches. Inspect Wallet's `settlement_outbox` for non-null `rejection_reason` separately. A business rejection rolls back wallet changes and records a refusal. The same relay publishes the rejected trade without the internal reason. Existing unpublished refusals become eligible on migration. Review any previously reconciled records before upgrading a non-demo database.
- This is a single internal KRaft broker with one partition per topic. A bad record can block consumption. No broker replication, dead-letter workflow or retention management for SQL outboxes is included. Submission, cancellation and non-fill status changes still use HTTP.

## Why cancel the remainder?

Matching has already committed a price and quantity when Wallet checks inventory. Reopening those shares could expose an order backed by unavailable inventory. Matching therefore stamps `trades.voided_at` and cancels any open remainder under row locks. Historical matched quantities stay in the book for audit. Filter on `voided_at IS NULL` when excluding voided matches. For final executions use settled receipts.

Orders processes the refusal independently and cancels both orders. Only successful settlements reduce the customer-visible remaining quantity. An earlier successful fill arriving later still counts without reopening the order. Notifications expose `outcome` as `SETTLED` or `REJECTED`. The two consumers can finish in either order. This leaves a window for additional matches before cancellation. There are no advance reservations.

The compensation script creates a two-share sell order, simulates inventory depletion for its synthetic account, then submits a one-share buy. It checks the void marker, canceled remainder, both notifications, original unfilled quantities, cash and share balances. Use a dedicated demo project with no other traders.

## Earlier local comparison

For the current code, see the [paired benchmark with raw CSV data](../../tests/load/README.md).

One run per mode, Docker Desktop (16 logical CPUs, about 7.7 GiB available to Docker), k6 1.4.2, two virtual users sharing two test accounts, 20 iterations after exercising each stack. Each iteration submits a sell then a crossing buy for one AAPL at $180. Timing starts at buy submission. The second measurement includes polling both histories with 50 ms sleeps. The baseline used the HTTP-only version before the Kafka migration. The overlay run includes the new notification ledger.

| Metric | HTTP baseline | Kafka overlay |
|---|---:|---:|
| Buy response median | 332 ms | 330 ms |
| Buy response p95 | 715 ms | 672 ms |
| Both filled median | 449 ms | 765 ms |
| Both filled p95 | 780 ms | 1,080 ms |
| Completed pairs/s | 1.72 | 1.69 |
| Failed HTTP requests | 0/80 | 0/193 |
| Successful checks | 60/60 | 60/60 |

The overlay recovered from a broker interruption but took longer to show both fills. Polling generated additional requests. These small samples do not establish a throughput gain or capacity limit. Repeat with multiple independent accounts and controlled load before drawing performance conclusions.

## Kafka concurrency after compensation was added

Run `python scripts/settlement.py --notifications --load --count 20 --vus 4` and repeat with 2 and 1. Each run creates a new pair of accounts shared by all virtual users. The harness checks final cash, shares and receipts. Each k6 iteration checks both submissions and waits for both reports.

Two consecutive descending sweeps on the same local stack gave the following results. Each cell shows run A / run B. Each run used 20 pairs.

| VUs | Both filled median (ms) | Both filled p95 (ms) | Pairs/s | k6 checks |
|---:|---:|---:|---:|---:|
| 4 | 1230 / 1450 | 3230 / 2210 | 1.57 / 1.94 | 60/60 each |
| 2 | 935 / 394 | 1560 / 496 | 1.31 / 3.47 | 60/60 each |
| 1 | 633 / 340 | 810 / 439 | 1.06 / 2.12 | 60/60 each |

An earlier ascending sweep reached 7.07 pairs/s at four VUs with a 632 ms p95. The difference between sweeps is substantial. The host was shared, polling adds requests and both traders are contention points. These runs validate correctness under concurrent submissions. They do not isolate the cost of compensation or establish a stable capacity figure.
