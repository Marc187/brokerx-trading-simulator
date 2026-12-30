# BrokerX Trading Simulator

**A simulated brokerage built with Java 21, Spring Boot, PostgreSQL, Kafka and React.**

What happens when a buyer wants five shares and only two are available? BrokerX matches two, keeps the remaining three open and lets the buyer cancel them without reversing the completed trade.

[Deployment](#deployment) · [Domain model](#domain-driven-design) · [Run locally](#run-locally) · [Screenshots](docs/demo/README.md) · [Architecture milestones](docs/architecture/milestones.md) · [Failures and benchmarks](docs/architecture/settlement.md)

## Deployment

[![BrokerX deployment on one Docker host with 15 containers, four PostgreSQL databases, Kafka, Mailpit, Prometheus and Grafana](docs/4plus1/deployment-view/current.svg)](docs/4plus1/deployment-view/current.svg)

The [Kafka overlay](compose.events.yml) runs **one instance of each service**. The [HTTP baseline](docker-compose.yml) runs 14 containers and uses direct callbacks instead of Kafka. The [original course diagram](docs/4plus1/deployment-view/deployment-diagram.png) shows the earlier VM design.

Each domain service has **one PostgreSQL 16 instance and one persistent volume**. The four databases hold different data. There are no standby or read replicas. Kafka also runs on a single broker with replication factor 1.

### Which calls go through the gateway?

| Caller | Route | Purpose |
| --- | --- | --- |
| Auth | API Gateway → NGINX → Wallet | Create a wallet when an account is verified. |
| Orders | API Gateway → NGINX → Wallet | Check the instrument, available cash or position before accepting an order. |
| Orders | Direct HTTP → Matching | Submit an order or cancel its unfilled remainder. |
| Matching | Direct HTTP → Orders | Report working, rejected or canceled status. |

In Kafka mode, Wallet consumes matched trades and publishes settlement outcomes. In HTTP mode, Matching calls Wallet and sends execution reports to Orders directly. The gateway blocks public access to internal matching and settlement routes.

## Domain-driven design

The service boundaries grew out of the [bounded context map](docs/ddd/bounded-contexts.puml), [domain model](docs/ddd/domain-model.png) and [use cases](docs/ddd/UC/). The key distinction is what each context means by an order. **Orders** owns the customer's instruction and records settled quantities. **Matching** owns the order book and tracks what can still trade. A match can consume liquidity before settlement succeeds.

**Auth** owns identity and account verification. **Wallet** owns cash and positions, so both sides of a transfer commit in one database transaction. The original design also modeled market data separately. In this demo, Wallet supplies simulated quotes and Orders delivers execution notifications.

## Trading demo

![A $180 limit order for five AAPL shares fills two. The trader cancels three and verifies $4,640 in cash.](docs/demo/trade.gif)

## Engineering highlights

- **Order matching.** A PostgreSQL order book selects compatible resting orders by price and creation time. [Matching loop](services/matching-service/src/main/java/com/brokerx/matchingservice/application/MatchingServiceAdapter.java)
- **Recovery.** Two transactional outboxes relay trades and settlement outcomes. A broker outage test recovered without a duplicate transfer. [Reproduce the outage](docs/architecture/settlement.md)
- **Compensation.** If inventory runs out after a match, Wallet rolls back the transfer. Matching voids the trade and Orders notifies both accounts. [End-to-end test](scripts/compensation.py)
- **Performance.** At four virtual users, HTTP completed 15.3-15.7 pairs/s and Kafka completed 10.2-11.6 pairs/s. Kafka adds recovery after interruption. [Reproduce the measurements](tests/load/README.md)

## Run locally

If the previous course stack is running, stop it first to free the local ports. This project uses separate database volumes under the Compose name `brokerx-portfolio`. Use Docker with Linux containers and Docker Compose v2.17 or newer. From the repository root, generate a local `.env` once using the command for your shell. Keep that file private.

**PowerShell 7**

```powershell
./scripts/init-env.ps1
```

**Linux or macOS**

```sh
sh scripts/init-env.sh
```

Build and start the stack, then check its status.

```sh
docker compose -f docker-compose.yml -f compose.events.yml up -d --build --wait
python scripts/demo.py
```

The script needs Python 3.10+ and a quiet local order book. It creates two fictional accounts, seeds starting positions, places real API orders and verifies the partial fill and cancellation. Sign in at [BrokerX](http://localhost:4000/login) with the generated credentials printed in your terminal. Keep them private. Each run creates new accounts. Use `--check` to suppress credentials.

To stop the demo, run `docker compose -f docker-compose.yml -f compose.events.yml stop`. Run the same command with `start` to resume. For the HTTP-only baseline, start a separate clean stack with `docker compose up -d --build --wait` after freeing the ports.

### Explore with a new account

1. Open [BrokerX](http://localhost:4000/) and register with a fictional email address.
2. Open the verification message in [Mailpit](http://localhost:8025/) and follow the link. Mail stays in the local inbox.
3. Sign in and deposit 1,000 virtual dollars. Check that your wallet reflects the deposit.
4. Submit a **BUY** order for one **AAPL** share with type **LIMIT**, price **175.00** and time in force **DAY**. Inspect your order history. Without a compatible seller, the order should remain open. Simulated prices do not create liquidity.
5. Open **Orders**, cancel the remaining quantity and verify the **Canceled** status. Open **Market** to compare the last 1, 5 or 10 minutes of simulated quotes.

Use `docker compose logs --tail=100 order-service matching-service` to investigate order failures. Database volumes persist between runs.

## Verify the demo

On a fresh local order book, run `python scripts/smoke.py` with Python 3.10 or newer. This creates a fictional account, reads its verification link from Mailpit, checks the balance after a virtual deposit, and submits a resting AAPL order. It then checks the price series, verifies a second user cannot cancel the order, and repeats the owner cancellation. The demo accounts and canceled order persist in the local database. A pre-existing compatible sell order can change the expected outcome.

CI runs the Java tests against isolated PostgreSQL databases and builds the React app. The Docker workflow runs the complete demo on a disposable GitHub-hosted runner. The course version deployed to a university VM. No VM credentials or self-hosted runner are required.

## How orders move

The diagram below shows the HTTP baseline. See the [Kafka sequence](docs/architecture/settlement.md) for asynchronous settlement.

```mermaid
flowchart LR
    UI[React] --> GW[Spring Cloud Gateway]
    GW --> N[NGINX]
    N --> A[Auth]
    N --> W[Wallet]
    N --> O[Orders]
    A -->|Create wallet| GW
    O -->|Pre-trade checks| GW
    O -->|Submit or cancel| M[Matching]
    M -->|Apply fill| W
    M -->|Status and execution reports| O
```

Submission to Matching uses internal HTTP. The Kafka overlay handles settlement. The baseline uses internal HTTP callbacks. The public gateway blocks direct access to these operations. Each of the four domain services owns a PostgreSQL database. The gateway exposes the API at `http://localhost:8080/api/v1`.

| Service | Responsibility | Example routes relative to the API base |
| --- | --- | --- |
| Auth | Registration, email verification and JWT sessions | `POST /auth/register`, `POST /auth/login` |
| Wallet | Cash, positions and instrument reference prices | `GET /wallets/me`, `GET /instruments`, `GET /instruments/{symbol}/history` |
| Orders | Pre-trade checks, order history and execution reports | `POST /orders`, `GET /orders/me`, `DELETE /orders/{id}` |
| Matching | Select resting orders and record trades | `POST /matching` (internal workflow) |

For example, a buy limit of $176 can match a resting sell at $175. If the buyer wants five shares and the seller offers two, the engine trades two at $175, then looks for another eligible seller for the remaining three. In Kafka mode, Wallet settles the match before Orders records the fill.

## Simulated quotes and cancellations

Wallet derives a bounded, deterministic price from the symbol, the database reference price and a five-second UTC interval. Prices move within approximately 2% of the reference, rounded to the instrument tick. The UI polls for prices and can reconstruct ten minutes of history without storing a time series. These are synthetic quotes, not actual trades. They affect portfolio valuations and pre-trade checks. A trade still needs a compatible counterparty.

An authenticated owner may cancel the remaining quantity of a working or partially filled order. Matching removes it from the active book before Orders updates its own record. Repeating a successful cancellation returns HTTP 204. After an ambiguous network failure, refresh history before retrying. [Cancellation and settlement details](docs/4plus1/order-flow.md).

## Repository layout

| Directory | Contents |
| --- | --- |
| [services](services/) | Gateway and four Spring Boot domain services |
| [frontend](frontend/) | React client |
| [infrastructure](infrastructure/) | NGINX, Prometheus and Grafana provisioning |
| [tests/load](tests/load/) | Local k6 read and order profiles |
| [docs](docs/) | Requirements, decisions and architecture views |

From the root, `mvn validate` checks the active module structure with Java 21. For each service the CI workflow publishes test results and a JaCoCo HTML report. The [Docker workflow](.github/workflows/docker-smoke.yml) tests the API against a fresh stack.

## Observe a request

- Check [Prometheus targets](http://localhost:9090/targets) for the gateway and four domain services. The [scrape configuration](infrastructure/prometheus/prometheus.yml) uses ten-second intervals.
- Open the preconfigured [Golden Signals dashboard](http://localhost:3000/d/brokerx-signals) using the local defaults (`admin` / `admin`). Generate traffic in the app and compare request rates and latency across services.

## Scope

BrokerX began as a LOG430 software architecture project at École de technologie supérieure (ÉTS). Use fictional data and local credentials only. The simulator has no connection to a real exchange.

The [original course milestones](docs/architecture/milestones.md) cover the monolith, service split and event-driven design. Kafka settlement and compensation were implemented afterward. This local demo uses one broker, simulated prices and fictional money. Inventory can change between validation and settlement.

[Requirements](docs/requirements.md) · [Documentation](docs/README.md) · [Architecture decisions](docs/adr/README.md)
