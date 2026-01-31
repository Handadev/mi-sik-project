import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';
import {
  BASE_URL,
  TEST_USERS,
  DEFAULT_HEADERS,
  THRESHOLDS,
  getSelectedScenario,
  getScenarioName,
  randomTestUser,
  handleRateLimitResponse,
} from '../config.js';
import { generateSummaryOutputs } from '../utils/report.js';

// 커스텀 메트릭
const loginFailRate = new Rate('login_fail_rate');
const loginDuration = new Trend('login_duration');
const rateLimitRate = new Rate('rate_limit_rate');

// 환경 변수에서 시나리오 선택
const selectedScenario = getSelectedScenario('load');
const scenarioName = getScenarioName();

export const options = {
  scenarios: {
    login_test: selectedScenario,
  },
  thresholds: {
    ...THRESHOLDS,
    login_fail_rate: ['rate<0.05'],
    login_duration: ['p(95)<200'],
  },
};

export default function () {
  // 다중 사용자 풀에서 랜덤 선택 또는 기본 사용자 사용
  const useRandomUser = __VU % 2 === 0; // 50%는 랜덤, 50%는 고정
  const user = useRandomUser ? randomTestUser() : TEST_USERS.regular;

  const payload = JSON.stringify({
    email: user.email,
    password: user.password,
  });

  const res = http.post(`${BASE_URL}/api/v1/auth/login`, payload, {
    headers: DEFAULT_HEADERS,
    tags: { endpoint: 'login' },
  });

  // Rate Limiting 처리
  const rateLimitResult = handleRateLimitResponse(res);
  rateLimitRate.add(rateLimitResult.rateLimited);

  if (rateLimitResult.rateLimited) {
    sleep(rateLimitResult.retryAfter || 1);
    return;
  }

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
  return generateSummaryOutputs(
    data,
    `login-${scenarioName}`,
    `Login Test (${scenarioName})`
  );
}
