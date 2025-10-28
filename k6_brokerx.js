import http from 'k6/http';
import { check, sleep } from 'k6';

// ----------- CONFIG (env overrides supported) -----------
const GW = __ENV.GW || 'http://localhost:8080/api/v1';
const TOK = __ENV.TOKEN || 'Bearer REDACTED';
const SYMS = ('AAPL,MSFT,GOOG,TSLA,AMZN').split(',');
const BUY_SELL = ['BUY'];
const TYPES = ['MARKET', 'LIMIT'];
const TIFS = ['DAY', 'IOC', 'FOK'];

// ---------- k6 OPTIONS ----------
export const options = {
  scenarios: {
    // A) ~800 orders per minute (≈13.4 rps)
    orders_via_gateway: {
      executor: 'constant-arrival-rate',
      rate: 800,
      timeUnit: '1s',
      duration: '3m',
      preAllocatedVUs: 1000,
      maxVUs: 3000,
      exec: 'post_order_via_gateway',
    },

    // B) (optional) Phase-2 benchmark: ≥800 orders/SECOND
    // phase2_benchmark: {
    //   executor: 'constant-arrival-rate',
    //   rate: 800,               // per timeUnit
    //   timeUnit: '1s',
    //   duration: '60s',
    //   preAllocatedVUs: 1000,   // tune based on headroom
    //   maxVUs: 3000,
    //   exec: 'post_order_via_gateway',
    //   tags: { path: 'gateway', kind: 'orders_post_phase2' },
    // },
  },

  thresholds: {
    http_req_failed: ['rate<0.01'],     // < 1% errors
    // Phase 2 latency target (P95 <= 250ms). Keep even for 800/min to watch perf.
    http_req_duration: ['p(95)<250'],   // tighten for phase 2
  },
};

// ---------- HELPERS ----------
function headers() {
  const h = {
    'Content-Type': 'application/json',
  };
  if (TOK) h['Authorization'] = TOK;
  return h;
}

function rnd(arr) {
  return arr[Math.floor(Math.random() * arr.length)];
}

function randomPrice(base = 100, spread = 5) {
  const p = base + (Math.random() * spread * (Math.random() < 0.5 ? -1 : 1));
  return Math.max(0.01, Math.round(p * 100) / 100);
}

function buildOrderPayload() {
  const idemKey = `${crypto.randomUUID()}`;
  const symbol = "AAPL";
  const side = "BUY";
  const type = "MARKET";
  const qty = Math.ceil(Math.random() * 50); // 1..50
  const tif = rnd(TIFS);

  const payload = {
    clientOrderId: idemKey,
    symbol,
    side,
    type,
    quantity: qty,
    tif: tif,
  };

  if (type === 'LIMIT') {
    payload.price = randomPrice(100, 3);
  }
  return payload;
}

// ----------- SCENARIO FUNC: POST /orders via gateway -----------
export function post_order_via_gateway() {
  const url = `${GW}/orders`;
  const body = JSON.stringify(buildOrderPayload());
  const res = http.post(url, body, { headers: headers() });

  // Accept either 201 (Created) or 202 (Accepted) or 200 (Created by some stacks)
  check(res, {
    'status 2xx/201/202': (r) => r.status >= 200 && r.status < 300,
  });

  // tiny pacing to avoid tight loops for local runs (rate executor controls arrival anyway)
  sleep(0.01);
}
