import http from 'k6/http';
import { check } from 'k6';
export const options = { scenarios: { orders: { executor: 'ramping-vus', stages: [{ duration: '20s', target: 20 }, { duration: '40s', target: 100 }, { duration: '20s', target: 0 }] } } };
export default function () {
  const body = JSON.stringify({ symbol: 'ACME', side: __VU % 2 ? 'BUY' : 'SELL', price: '100.00', quantity: 10, accountId: `load-${__VU}` });
  const r = http.post(`${__ENV.BASE_URL || 'http://localhost:8080'}/api/v1/orders`, body, { headers: { 'Content-Type': 'application/json' } });
  check(r, { 'accepted': x => x.status === 200 });
}
FT:Trusha Suresh Dongarwar:2905