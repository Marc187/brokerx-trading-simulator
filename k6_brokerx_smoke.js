
import http from 'k6/http';
import { check, sleep, group } from 'k6';

const viaGateway = {
  executor: 'ramping-vus',
  startVUs: 1,
  stages: [
    { duration: '30s', target: 100 },
    { duration: '1m',  target: 200 },
    { duration: '30s', target: 300  },
  ],
  gracefulStop: '10s',
  exec: 'hit_gateway',
  tags: { path: 'gateway' },
};

const directInternal = {
  executor: 'ramping-vus',
  startVUs: 1,
  stages: [
    { duration: '30s', target: 10 },
    { duration: '1m',  target: 50 },
    { duration: '30s', target: 0  },
  ],
  gracefulStop: '10s',
  exec: 'hit_internal',
  tags: { path: 'direct' },
  startTime: '5s',
};

export const options = {
  scenarios: {
    // Scenario A: via API Gateway (default)
    via_gateway: viaGateway,

    // Scenario B: direct-to-service (join docker network to use this)
    // direct_internal: directInternal,
  },

  thresholds: {
    http_req_failed: ['rate<0.01'],           // <1% errors
    http_req_duration: ['p(95)<300'],         // P95 < 300ms
  },
};

const GW = __ENV.GW || 'http://localhost:8080/api/v1';
const ORD = __ENV.ORD || 'http://order-service:8080';
const WAL = __ENV.WAL || 'http://wallet-service:8080';
const AUT = __ENV.AUT || 'http://auth-service:8080';
const MAT = __ENV.MAT || 'http://matching-service:8080';

// -------- Scenario A: via API Gateway --------
export function hit_gateway() {
  group('gateway health checks', () => {
    let res1 = http.get(`${GW}/orders/actuator/health`, { tags: { name: 'gw_orders_health' } });
    let res2 = http.get(`${GW}/wallets/actuator/health`, { tags: { name: 'gw_wallets_health' } });
    let res3 = http.get(`${GW}/auth/actuator/health`, { tags: { name: 'gw_auth_health' } });
    let res4 = http.get(`${GW}/matching/actuator/health`, { tags: { name: 'gw_matching_health' } });

    check(res1, { 'orders 200': r => r.status === 200 });
    check(res2, { 'wallets 200': r => r.status === 200 });
    check(res3, { 'auth 200': r => r.status === 200 });
    check(res4, { 'matching 200': r => r.status === 200 });
  });

  // TODO: replace with real business endpoints to exercise DB, etc.
  sleep(1);
}

// -------- Scenario B: direct to internal services --------
export function hit_internal() {
  group('direct internal health', () => {
    let r1 = http.get(`${ORD}/orders/actuator/health`, { tags: { name: 'direct_orders_health' } });
    let r2 = http.get(`${WAL}/wallets/actuator/health`, { tags: { name: 'direct_wallets_health' } });
    let r3 = http.get(`${AUT}/auth/actuator/health`, { tags: { name: 'direct_auth_health' } });
    let r4 = http.get(`${MAT}/matching/actuator/health`, { tags: { name: 'direct_matching_health' } });

    check(r1, { 'orders 200': r => r.status === 200 });
    check(r2, { 'wallets 200': r => r.status === 200 });
    check(r3, { 'auth 200': r => r.status === 200 });
    check(r4, { 'matching 200': r => r.status === 200 });
  });

  sleep(1);
}
