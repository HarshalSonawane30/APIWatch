import http from 'k6/http';
import { check, sleep } from 'k6';

const baseUrl = (__ENV.BASE_URL || 'http://localhost:8081').replace(/\/+$/, '');
const token = __ENV.JWT_TOKEN;

export const options = {
  stages: [
    { duration: '30s', target: 10 },
    { duration: '1m', target: 50 },
    { duration: '30s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.05'],
    http_req_duration: ['p(95)<1000'],
  },
};

export default function () {
  if (!token) {
    throw new Error('Set JWT_TOKEN in the environment before running k6.');
  }

  const response = http.get(`${baseUrl}/api/monitoring/dashboard`, {
    headers: { Authorization: `Bearer ${token}` },
    tags: { endpoint: 'dashboard' },
  });

  check(response, {
    'dashboard responds with HTTP 200': (result) => result.status === 200,
  });

  sleep(1);
}
