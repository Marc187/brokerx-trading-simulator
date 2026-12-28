# Local performance checks

Start the [demo](../../README.md) on its default ports and sign in with a disposable funded account. Supply its raw JWT through the process environment variable `TOKEN` without a Bearer prefix. Never commit the token or put it in a shared command history. Clear the variable after testing.

From the repository root with k6 installed, run one profile at a time.

- `k6 run tests/load/k6_brokerx.js` reads the wallet, orders and instrument list for 30 seconds.
- `k6 run tests/load/load-test-orders.js` writes five one-share AAPL limit orders at $175 each. Use at least $1,000 of virtual funds. Orders persist.

Record the commit, CPU and RAM limits, initial book, warm-up, request count, failed checks, throughput and p95 latency with each run. HTTP latency measures the API response. It does not measure time to settlement. These profiles have no published benchmark results yet.
