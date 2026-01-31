import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';
import {
  BASE_URL,
  TEST_USERS,
  DEFAULT_HEADERS,
  THRESHOLDS,
  SCENARIOS,
  checkResponse,
} from '../config.js';

// 커스텀 메트릭
const loginFailRate = new Rate('login_fail_rate');
const loginDuration = new Trend('login_duration');

export const options = {
  scenarios: {
    login_test: SCENARIOS.load,
  },
  thresholds: {
    ...THRESHOLDS,
    'login_fail_rate': ['rate<0.05'],
    'login_duration': ['p(95)<200'],
  },
};

export default function () {
  const payload = JSON.stringify({
    email: TEST_USERS.regular.email,
    password: TEST_USERS.regular.password,
  });

  const res = http.post(
    `${BASE_URL}/api/v1/auth/login`,
    payload,
    {
      headers: DEFAULT_HEADERS,
      tags: { endpoint: 'login' },
    }
  );

  // 응답 검증
  const checkResult = check(res, {
    'login status is 200': (r) => r.status === 200,
    'has access token': (r) => {
      try {
        const body = JSON.parse(r.body);
        return body.data && body.data.accessToken;
      } catch {
        return false;
      }
    },
    'response time < 200ms': (r) => r.timings.duration < 200,
  });

  // 메트릭 기록
  loginFailRate.add(!checkResult);
  loginDuration.add(res.timings.duration);

  // 로그인 성공 시 토큰으로 추가 요청 테스트
  if (res.status === 200) {
    try {
      const body = JSON.parse(res.body);
      const token = body.data.accessToken;

      // 내 정보 조회
      const meRes = http.get(`${BASE_URL}/api/v1/users/me`, {
        headers: {
          ...DEFAULT_HEADERS,
          Authorization: `Bearer ${token}`,
        },
        tags: { endpoint: 'me' },
      });

      check(meRes, {
        'me status is 200': (r) => r.status === 200,
      });
    } catch (e) {
      console.error('Token parsing error:', e.message);
    }
  }

  sleep(1);
}

export function handleSummary(data) {
  return {
    'stdout': textSummary(data, { indent: ' ', enableColors: true }),
    'results/login-summary.json': JSON.stringify(data, null, 2),
  };
}

function textSummary(data, options) {
  const { metrics } = data;
  let output = '\n=== Login Test Summary ===\n\n';

  output += `Total Requests: ${metrics.http_reqs?.values?.count || 0}\n`;
  output += `Failed Requests: ${metrics.http_req_failed?.values?.rate * 100 || 0}%\n`;
  output += `Avg Duration: ${metrics.http_req_duration?.values?.avg?.toFixed(2) || 0}ms\n`;
  output += `P95 Duration: ${metrics.http_req_duration?.values?.['p(95)']?.toFixed(2) || 0}ms\n`;
  output += `Login Fail Rate: ${metrics.login_fail_rate?.values?.rate * 100 || 0}%\n`;

  return output;
}
