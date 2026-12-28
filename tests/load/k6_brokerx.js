import http from 'k6/http';
import { check, sleep } from 'k6';

if (!__ENV.TOKEN) throw new Error('Set TOKEN to a local demo session JWT');
const headers = { Authorization: 'Bearer ' + __ENV.TOKEN };
export const options = {
  vus: 2, duration: '30s',
  thresholds: { checks: ['rate==1'], http_req_failed: ['rate==0'] },
};

export default function () {
  for (const path of ['wallets/me', 'orders/me', 'instruments']) {
    const res = http.get('http://127.0.0.1:8080/api/v1/' + path, { headers, redirects: 0 });
    check(res, { [path + ' responds']: r => r.status === 200 });
  }
  sleep(1);
}
