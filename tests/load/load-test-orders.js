import http from 'k6/http';
import { check, sleep } from 'k6';

if (!__ENV.TOKEN) throw new Error('Set TOKEN to a local demo session JWT');
const base = 'http://127.0.0.1:8080/api/v1';
const headers = { Authorization: 'Bearer ' + __ENV.TOKEN, 'Content-Type': 'application/json' };

export const options = {
  vus: 1,
  iterations: 5,
  thresholds: { checks: ['rate==1'], http_req_failed: ['rate==0'] },
};

export default function () {
  const id = crypto.randomUUID();
  const response = http.post(base + '/orders', JSON.stringify({
    clientOrderId: id, symbol: 'AAPL', side: 'BUY', type: 'LIMIT',
    quantity: 1, limitPrice: 175, tif: 'DAY',
  }), { headers, redirects: 0 });
  check(response, {
    'order accepted': r => r.status === 200 && Boolean(r.json('orderId')),
  });
  sleep(1);
}
