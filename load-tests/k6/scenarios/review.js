import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';
import {
  BASE_URL,
  TEST_USERS,
  DEFAULT_HEADERS,
  authHeader,
  THRESHOLDS,
  SCENARIOS,
} from '../config.js';

// 커스텀 메트릭
const reviewFailRate = new Rate('review_fail_rate');
const reviewListDuration = new Trend('review_list_duration');
const reviewCreateDuration = new Trend('review_create_duration');

export const options = {
  scenarios: {
    review_test: SCENARIOS.load,
  },
  thresholds: {
    ...THRESHOLDS,
    'review_fail_rate': ['rate<0.05'],
    'review_list_duration': ['p(95)<100'],
    'review_create_duration': ['p(95)<300'],
  },
};

// 로그인하여 토큰 획득
function login() {
  const payload = JSON.stringify({
    email: TEST_USERS.regular.email,
    password: TEST_USERS.regular.password,
  });

  const res = http.post(
    `${BASE_URL}/api/v1/auth/login`,
    payload,
    { headers: DEFAULT_HEADERS }
  );

  if (res.status === 200) {
    try {
      const body = JSON.parse(res.body);
      return body.data?.accessToken;
    } catch {
      return null;
    }
  }
  return null;
}

// VU별로 한 번만 로그인
export function setup() {
  const token = login();
  if (!token) {
    console.error('Login failed in setup');
  }
  return { token };
}

export default function (data) {
  const { token } = data;
  const headers = token ? authHeader(token) : DEFAULT_HEADERS;

  // 시나리오 1: 리뷰 목록 조회 (공개)
  const listRes = http.get(
    `${BASE_URL}/api/v1/reviews?page=0&size=20`,
    {
      headers: DEFAULT_HEADERS,
      tags: { endpoint: 'reviews' },
    }
  );

  const listCheck = check(listRes, {
    'review list status is 200': (r) => r.status === 200,
    'review list has content': (r) => {
      try {
        const body = JSON.parse(r.body);
        return body.data !== undefined;
      } catch {
        return false;
      }
    },
    'review list response time < 100ms': (r) => r.timings.duration < 100,
  });

  reviewListDuration.add(listRes.timings.duration);

  sleep(0.5);

  // 시나리오 2: 특정 레스토랑 리뷰 조회
  // 먼저 레스토랑 목록에서 ID를 가져옴
  const restaurantsRes = http.get(
    `${BASE_URL}/api/v1/restaurants?page=0&size=5`,
    { headers: DEFAULT_HEADERS }
  );

  let restaurantId = null;
  if (restaurantsRes.status === 200) {
    try {
      const body = JSON.parse(restaurantsRes.body);
      if (body.data?.content?.length > 0) {
        restaurantId = body.data.content[0].id;
      }
    } catch {
      // ignore
    }
  }

  if (restaurantId) {
    const restaurantReviewsRes = http.get(
      `${BASE_URL}/api/v1/reviews?restaurantId=${restaurantId}&page=0&size=10`,
      {
        headers: DEFAULT_HEADERS,
        tags: { endpoint: 'restaurant_reviews' },
      }
    );

    check(restaurantReviewsRes, {
      'restaurant reviews status is 200': (r) => r.status === 200,
    });
  }

  sleep(0.5);

  // 시나리오 3: 리뷰 작성 (인증 필요, 낮은 비율로 실행)
  if (token && Math.random() < 0.1 && restaurantId) {
    const reviewPayload = JSON.stringify({
      restaurantId: restaurantId,
      content: `k6 부하 테스트 리뷰 - ${new Date().toISOString()}`,
      rating: Math.floor(Math.random() * 5) + 1,
    });

    const createRes = http.post(
      `${BASE_URL}/api/v1/reviews`,
      reviewPayload,
      {
        headers,
        tags: { endpoint: 'review_create' },
      }
    );

    const createCheck = check(createRes, {
      'review create status is 201 or 200': (r) => r.status === 201 || r.status === 200,
      'review create response time < 300ms': (r) => r.timings.duration < 300,
    });

    reviewCreateDuration.add(createRes.timings.duration);
    reviewFailRate.add(!createCheck);
  } else {
    reviewFailRate.add(!listCheck);
  }

  sleep(1);
}

export function handleSummary(data) {
  return {
    'stdout': textSummary(data),
    'results/review-summary.json': JSON.stringify(data, null, 2),
  };
}

function textSummary(data) {
  const { metrics } = data;
  let output = '\n=== Review Test Summary ===\n\n';

  output += `Total Requests: ${metrics.http_reqs?.values?.count || 0}\n`;
  output += `Failed Requests: ${(metrics.http_req_failed?.values?.rate * 100 || 0).toFixed(2)}%\n`;
  output += `\nDuration:\n`;
  output += `  List P95: ${metrics.review_list_duration?.values?.['p(95)']?.toFixed(2) || 0}ms\n`;
  output += `  Create P95: ${metrics.review_create_duration?.values?.['p(95)']?.toFixed(2) || 'N/A'}ms\n`;
  output += `\nReview Fail Rate: ${(metrics.review_fail_rate?.values?.rate * 100 || 0).toFixed(2)}%\n`;

  return output;
}
