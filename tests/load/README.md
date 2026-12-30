# HTTP and Kafka settlement benchmark

Both modes use the same Java and React sources, separate fresh PostgreSQL volumes and the same Docker Desktop host (16 logical CPUs and 7.7 GiB). Run from the repository root after [environment setup](../../README.md#run-locally). Stop other BrokerX stacks first. No token is required. The Python driver creates fictional users, deposits virtual cash and seeds shares through local Docker.

```sh
docker compose -p brokerx-bench-http up -d --build --wait
python scripts/benchmark.py http results-http.csv
docker compose -p brokerx-bench-http stop

docker compose -p brokerx-bench-events -f docker-compose.yml -f compose.events.yml up -d --build --wait
python scripts/benchmark.py events results-events.csv
docker compose -p brokerx-bench-events -f docker-compose.yml -f compose.events.yml stop
```

The driver refuses to overwrite a CSV. Each mode starts with a discarded two-user warm-up, then runs 1, 2, 4, 4, 2 and 1 virtual users. Each run uses 20 one-share pairs at $180 for AAPL, with one fresh buyer and seller shared by the virtual users. k6 1.4.2 submits the sell before timing the buy. It checks both HTTP responses and polls both histories until filled, sleeping 50 ms between attempts. After every run, the driver verifies balances, positions and the same set of 20 settlement IDs for both accounts.

## Results

The ranges below are the minimum and maximum of two runs at each level. Each p95 is computed within its own run. Raw data includes the excluded warm-ups and buy acknowledgement latency.

| Mode | VUs | Pairs/s | Median to both fills (ms) | p95 to both fills (ms) | HTTP requests |
| --- | ---: | ---: | ---: | ---: | ---: |
| [http](http.csv) | 1 | 5.122 - 7.211 | 87.5 - 128.5 | 121.05 - 154.65 | 160 |
| [http](http.csv) | 2 | 9.182 - 11.239 | 110.0 - 143.5 | 194.7 - 198.6 | 160 |
| [http](http.csv) | 4 | 15.309 - 15.7 | 153.5 - 167.0 | 210.15 - 267.0 | 160 |
| [events](events.csv) | 1 | 3.17 - 3.441 | 227.5 - 246.0 | 299.0 - 361.1 | 261 |
| [events](events.csv) | 2 | 5.435 - 6.68 | 253.0 - 264.5 | 271.0 - 696.35 | 266 |
| [events](events.csv) | 4 | 10.217 - 11.607 | 250.0 - 276.0 | 294.2 - 407.05 | 273 |

All 720 checks passed across 240 measured pairs. Both modes were free of HTTP errors. Kafka required more history reads and had a higher observed fill latency in these runs. Choose the overlay to demonstrate [interruption recovery and compensation](../../docs/architecture/settlement.md). This short, shared-account experiment includes polling, ran HTTP first and used a shared host. It cannot establish capacity or demonstrate compliance with a production SLO.

## Other profiles

Start the [demo](../../README.md) on its default ports and sign in with a disposable funded account. Supply its raw JWT through the process environment variable `TOKEN` without a Bearer prefix. Never commit the token or put it in a shared command history. Clear the variable after testing.

From the repository root with k6 installed, run one profile at a time.

- `k6 run tests/load/k6_brokerx.js` reads the wallet, orders and instrument list for 30 seconds.
- `k6 run tests/load/load-test-orders.js` writes five one-share AAPL limit orders at $175 each. Use at least $1,000 of virtual funds. Orders persist.

Record the commit, CPU and RAM limits, initial book, warm-up, request count, failed checks, throughput and p95 latency with each run. HTTP latency measures the API response. It does not measure time to settlement. These profiles have no published benchmark results yet.
