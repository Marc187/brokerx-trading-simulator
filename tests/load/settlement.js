// Invoked through scripts/settlement.py --load with disposable test accounts.
import http from 'k6/http';
import { check, fail, sleep } from 'k6';
import { Trend } from 'k6/metrics';

const api = 'http://host.docker.internal:8080/api/v1/orders';
const buyLatency = new Trend('buy_ack_ms', true);
const fillLatency = new Trend('both_filled_ms', true);
export const options = {
  vus: Number(__ENV.TRADERS || 2), iterations: Number(__ENV.PAIRS),
  thresholds: { checks: ['rate==1'], http_req_failed: ['rate==0'] },
};
function optionsFor(token) {
  return { headers: { Authorization: 'Bearer ' + token, 'Content-Type': 'application/json' } };
}
function submit(side, token) {
  const id = 'xxxxxxxx-xxxx-4xxx-8xxx-xxxxxxxxxxxx'.replace(/x/g,
    () => Math.floor(Math.random() * 16).toString(16));
  const r = http.post(api, JSON.stringify({ clientOrderId: id, side, type: 'LIMIT',
    symbol: 'AAPL', limitPrice: 180, quantity: 1, tif: 'DAY' }), optionsFor(token));
  if (!check(r, { accepted: x => x.status >= 200 && x.status < 300 })) fail(side + ' failed');
  return r.json('orderId');
}
function filled(token, id) {
  const r = http.get(api + '/me', optionsFor(token));
  return r.status === 200 && r.json().some(row => row.id === id && row.status === 'FILLED');
}
export default function () {
  const sell = submit('SELL', __ENV.SELLER);
  const start = Date.now();
  const buy = submit('BUY', __ENV.BUYER);
  buyLatency.add(Date.now() - start);
  while (Date.now() - start < 30000) {
    if (filled(__ENV.BUYER, buy) && filled(__ENV.SELLER, sell)) {
      fillLatency.add(Date.now() - start);
      check(true, { settled: x => x });
      return;
    }
    sleep(0.05);
  }
  check(false, { settled: x => x });
}

// Return only numeric metrics. Never export headers or session tokens.
export function handleSummary(data) {
  const m = data.metrics;
  return { stdout: JSON.stringify({
    pairs: m.iterations.values.count,
    pairs_s: m.iterations.values.rate,
    checks: m.checks.values.passes,
    failed_checks: m.checks.values.fails,
    requests: m.http_reqs.values.count,
    error_rate: m.http_req_failed.values.rate,
    ack_p95_ms: m.buy_ack_ms.values['p(95)'],
    fill_median_ms: m.both_filled_ms.values.med,
    fill_p95_ms: m.both_filled_ms.values['p(95)'],
  }) };
}
