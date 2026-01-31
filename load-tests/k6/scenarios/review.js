import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';
import {
  BASE_URL,
  TEST_USERS,
  DEFAULT_HEADERS,
  authHeader,
  THRESHOLDS,
  getSelectedScenario,
  getScenarioName,
  randomTestUser,
  handleRateLimitResponse,
} from '../config.js';
import { generateSummaryOutputs } from '../utils/report.js';

// 커스텀 메트릭
const reviewFailRate = new Rate('review_fail_rate');
const reviewListDuration = new Trend('review_list_duration');
const reviewCreateDuration = new Trend('review_create_duration');
const rateLimitRate = new Rate('rate_limit_rate');

// 환경 변수에서 시나리오 선택
const selectedScenario = getSelectedScenario('load');
const scenarioName = getScenarioName();

export const options = {
  scenarios: {
    review_test: selectedScenario,
  },
  thresholds: {
    ...THRESHOLDS,
    review_fail_rate: ['rate<0.05'],
    review_list_duration: ['p(95)<100'],
    review_create_duration: ['p(95)<300'],
  },
};

// 로그인하여 토큰 획득
function login(user) {
  const payload = JSON.stringify({
    email: user.email,
    password: user.password,
  });

  const res = http.post(`${BASE_URL}/api/v1/auth/login`, payload, {
    headers: DEFAULT_HEADERS,
  });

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
  // 여러 사용자로 토큰 획득 시도
  const tokens = [];
  const users = [TEST_USERS.regular, ...Array(5).fill(null).map(randomTestUser)];

  for (const user of users) {
    const token = login(user);
    if (token) {
      tokens.push(token);
    }
  }

  if (tokens.length === 0) {
    console.error('Login failed in setup - no tokens acquired');
  } else {
    console.log(`Setup: Acquired ${tokens.length} tokens`);
  }

  return { tokens };
}

export default function (data) {
  const { tokens } = data;
  // VU 번호에 따라 토큰 선택 (라운드 로빈)
  const token = tokens.length > 0 ? tokens[__VU % tokens.length] : null;
  const headers = token ? authHeader(token) : DEFAULT_HEADERS;

  let rateLimited = false;

  // 시나리오 1: 리뷰 목록 조회 (공개)
  const listRes = http.get(`${BASE_URL}/api/v1/reviews?page=0&size=20`, {
    headers: DEFAULT_HEADERS,
    tags: { endpoint: 'reviews' },
  });

  // Rate Limiting 체크
  const listRateLimitResult = handleRateLimitResponse(listRes);
  rateLimitRate.add(listRateLimitResult.rateLimited);
  if (listRateLimitResult.rateLimited) {
    rateLimited = true;
    sleep(listRateLimitResult.retryAfter || 1);
  }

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

    // Rate Limiting 체크
    const reviewsRateLimitResult = handleRateLimitResponse(restaurantReviewsRes);
    rateLimitRate.add(reviewsRateLimitResult.rateLimited);
    if (reviewsRateLimitResult.rateLimited) {
      rateLimited = true;
      sleep(reviewsRateLimitResult.retryAfter || 1);
    }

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

    const createRes = http.post(`${BASE_URL}/api/v1/reviews`, reviewPayload, {
      headers,
      tags: { endpoint: 'review_create' },
    });

    // Rate Limiting 체크
    const createRateLimitResult = handleRateLimitResponse(createRes);
    rateLimitRate.add(createRateLimitResult.rateLimited);
    if (createRateLimitResult.rateLimited) {
      rateLimited = true;
      sleep(createRateLimitResult.retryAfter || 1);
    }

    const createCheck = check(createRes, {
      'review create status is 201 or 200': (r) =>
        r.status === 201 || r.status === 200,
      'review create response time < 300ms': (r) => r.timings.duration < 300,
    });

    reviewCreateDuration.add(createRes.timings.duration);

    if (!rateLimited) {
      reviewFailRate.add(!createCheck);
    }
  } else if (!rateLimited) {
    reviewFailRate.add(!listCheck);
  }

  sleep(1);
}

export function handleSummary(data) {
  return generateSummaryOutputs(
    data,
    `review-${scenarioName}`,
    `Review Test (${scenarioName})`
  );
}
