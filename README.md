# BrokerX

BrokerX is a simulated brokerage for exploring how a trading system handles orders across service boundaries. A React client lets you register, deposit virtual funds, submit orders and inspect your portfolio. The Java matching engine pairs compatible orders in a PostgreSQL order book.

[Requirements](docs/requirements.md) · [Documentation](docs/README.md) · [Architecture evolution](docs/architecture/evolution.md) · [Order placement](services/order-service/src/main/java/com/brokerx/orderservice/application/OrderServiceAdapter.java) · [Matching engine](services/matching-service/src/main/java/com/brokerx/matchingservice/application/MatchingServiceAdapter.java)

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
docker compose up -d --build --wait
docker compose ps
```

1. Open [BrokerX](http://localhost:4000/) and register with a fictional email address.
2. Open the verification message in [Mailpit](http://localhost:8025/) and follow the link. Mail stays in the local inbox.
3. Sign in and deposit 1,000 virtual dollars. Check that your wallet reflects the deposit.
4. Submit a **BUY** order for one **AAPL** share with type **LIMIT**, price **175.00** and time in force **DAY**. Inspect your order history. Without a compatible seller, the order should remain open. Simulated prices do not create liquidity.
5. Open **Orders**, cancel the remaining quantity and verify the **Canceled** status. Open **Market** to compare the last 1, 5 or 10 minutes of simulated quotes.

Use `docker compose logs --tail=100 order-service matching-service` to investigate order failures. Stop with `docker compose down`. Database volumes persist between runs.

## Verify the demo

On a fresh local order book, run `python scripts/smoke.py` with Python 3.10 or newer. This creates a fictional account, reads its verification link from Mailpit, checks the balance after a virtual deposit, and submits a resting AAPL order. It then checks the price series, verifies a second user cannot cancel the order, and repeats the owner cancellation. The demo accounts and canceled order persist in the local database. A pre-existing compatible sell order can change the expected outcome.

CI runs the Java tests against isolated PostgreSQL databases and builds the React app. The Docker workflow runs the complete demo on a disposable GitHub-hosted runner. The course version deployed to a university VM. No VM credentials or self-hosted runner are required.

## How orders move

```mermaid
flowchart LR
    UI[React] --> GW[Spring Cloud Gateway]
    GW --> N[NGINX]
    N --> A[Auth]
    N --> W[Wallet]
    N --> O[Orders]
    M[Matching]
    O -->|Submit or cancel| M
    M -->|Execution reports| O
    M -->|Apply fill| W
```

Matching, settlement and execution callbacks use internal HTTP routes. The public gateway blocks access to these operations. Each of the four domain services owns a PostgreSQL database. The gateway exposes the API at `http://localhost:8080/api/v1`.

| Service | Responsibility | Example routes relative to the API base |
| --- | --- | --- |
| Auth | Registration, email verification and JWT sessions | `POST /auth/register`, `POST /auth/login` |
| Wallet | Cash, positions and instrument reference prices | `GET /wallets/me`, `GET /instruments`, `GET /instruments/{symbol}/history` |
| Orders | Pre-trade checks, order history and execution reports | `POST /orders`, `GET /orders/me`, `DELETE /orders/{id}` |
| Matching | Select resting orders and record trades | `POST /matching` (internal workflow) |

For example, a buy limit of $176 can match a resting sell at $175. If the buyer wants five shares and the seller offers two, the engine trades two at $175, then looks for another eligible seller for the remaining three. It sends a fill to Wallet and reports the updated quantities to Orders.

## Simulated quotes and cancellations

Wallet derives a bounded, deterministic price from the symbol, the database reference price and a five-second UTC interval. Prices move within approximately 2% of the reference, rounded to the instrument tick. The UI polls for prices and can reconstruct ten minutes of history without storing a time series. These are synthetic quotes, not actual trades. They affect portfolio valuations and pre-trade checks. A trade still needs a compatible counterparty.

An authenticated owner may cancel the remaining quantity of a working or partially filled order. Matching removes it from the active book before Orders updates its own record. Repeating a successful cancellation returns HTTP 204. After an ambiguous network failure, refresh history before retrying. [Cancellation and settlement details](docs/4plus1/order-flow.md).

## Repository layout

| Directory | Contents |
| --- | --- |
| [services](services/) | Gateway and four active Spring Boot services, plus two inactive prototypes |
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

The default stack uses HTTP. For [Kafka settlement, recovery tests and benchmark results](docs/architecture/settlement.md), start the same project with the event overlay.

```sh
docker compose -f docker-compose.yml -f compose.events.yml up -d --build --wait
```

Matching records trades in a transactional outbox. Wallet consumes them and publishes settlements through a second outbox. Orders records both execution reports and notifies signed-in traders through authenticated long polling. Submission and cancellation still use HTTP. When Wallet declines a trade, Matching voids it and cancels any open remainder. Orders notifies both traders. Run `python scripts/compensation.py` on the local Kafka demo to reproduce a shortage. See [architecture evolution](docs/architecture/evolution.md).
