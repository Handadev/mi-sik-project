import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';
import {
  BASE_URL,
  DEFAULT_HEADERS,
  THRESHOLDS,
  getSelectedScenario,
  getScenarioName,
  randomLocation,
  randomExtendedKeyword,
  handleRateLimitResponse,
} from '../config.js';
import { generateSummaryOutputs } from '../utils/report.js';

// 커스텀 메트릭
const searchFailRate = new Rate('search_fail_rate');
const nearbyDuration = new Trend('nearby_duration');
const searchDuration = new Trend('search_duration');
const listDuration = new Trend('list_duration');
const rateLimitRate = new Rate('rate_limit_rate');

// 환경 변수에서 시나리오 선택
const selectedScenario = getSelectedScenario('load');
const scenarioName = getScenarioName();

export const options = {
  scenarios: {
    search_test: selectedScenario,
  },
  thresholds: {
    ...THRESHOLDS,
    search_fail_rate: ['rate<0.05'],
    nearby_duration: ['p(95)<200'],
    search_duration: ['p(95)<200'],
    list_duration: ['p(95)<100'],
  },
};

export default function () {
  let rateLimited = false;

  // 시나리오 1: 인기 레스토랑 목록 조회
  const listRes = http.get(`${BASE_URL}/api/v1/restaurants/popular?page=0&size=20`, {
    headers: DEFAULT_HEADERS,
    tags: { endpoint: 'restaurants' },
  });

  // Rate Limiting 체크
  const listRateLimitResult = handleRateLimitResponse(listRes);
  rateLimitRate.add(listRateLimitResult.rateLimited);
  if (listRateLimitResult.rateLimited) {
    rateLimited = true;
    sleep(listRateLimitResult.retryAfter || 1);
  }

  const listCheck = check(listRes, {
    'list status is 200': (r) => r.status === 200,
    'list has content': (r) => {
      try {
        const body = JSON.parse(r.body);
        return body.data && Array.isArray(body.data.content);
      } catch {
        return false;
      }
    },
    'list response time < 100ms': (r) => r.timings.duration < 100,
  });

  listDuration.add(listRes.timings.duration);

  sleep(0.5);

  // 시나리오 2: 위치 기반 검색
  const location = randomLocation();
  const nearbyRes = http.get(
    `${BASE_URL}/api/v1/restaurants/nearby?lat=${location.lat}&lng=${location.lng}&radius=${location.radius}`,
    {
      headers: DEFAULT_HEADERS,
      tags: { endpoint: 'nearby' },
    }
  );

  // Rate Limiting 체크
  const nearbyRateLimitResult = handleRateLimitResponse(nearbyRes);
  rateLimitRate.add(nearbyRateLimitResult.rateLimited);
  if (nearbyRateLimitResult.rateLimited) {
    rateLimited = true;
    sleep(nearbyRateLimitResult.retryAfter || 1);
  }

  const nearbyCheck = check(nearbyRes, {
    'nearby status is 200': (r) => r.status === 200,
    'nearby has results': (r) => {
      try {
        const body = JSON.parse(r.body);
        return body.data !== undefined;
      } catch {
        return false;
      }
    },
    'nearby response time < 200ms': (r) => r.timings.duration < 200,
  });

  nearbyDuration.add(nearbyRes.timings.duration);

  sleep(0.5);

  // 시나리오 3: 키워드 검색 (확장된 키워드 사용)
  const keyword = randomExtendedKeyword();
  const searchRes = http.get(
    `${BASE_URL}/api/v1/restaurants/search?keyword=${encodeURIComponent(keyword)}&page=0&size=20`,
    {
      headers: DEFAULT_HEADERS,
      tags: { endpoint: 'search' },
    }
  );

  // Rate Limiting 체크
  const searchRateLimitResult = handleRateLimitResponse(searchRes);
  rateLimitRate.add(searchRateLimitResult.rateLimited);
  if (searchRateLimitResult.rateLimited) {
    rateLimited = true;
    sleep(searchRateLimitResult.retryAfter || 1);
  }

  const searchCheck = check(searchRes, {
    'search status is 200': (r) => r.status === 200,
    'search response time < 200ms': (r) => r.timings.duration < 200,
  });

  searchDuration.add(searchRes.timings.duration);

  // Rate Limit이 발생하지 않은 경우에만 실패율 계산
  if (!rateLimited) {
    searchFailRate.add(!listCheck || !nearbyCheck || !searchCheck);
  }

  // 시나리오 4: 레스토랑 상세 조회 (목록에서 첫 번째 항목)
  if (listRes.status === 200) {
    try {
      const body = JSON.parse(listRes.body);
      if (body.data?.content?.length > 0) {
        const restaurantId = body.data.content[0].id;

        const detailRes = http.get(
          `${BASE_URL}/api/v1/restaurants/${restaurantId}`,
          {
            headers: DEFAULT_HEADERS,
            tags: { endpoint: 'restaurant_detail' },
          }
        );

        check(detailRes, {
          'detail status is 200': (r) => r.status === 200,
          'detail response time < 80ms': (r) => r.timings.duration < 80,
        });
      }
    } catch (e) {
      console.error('Detail fetch error:', e.message);
    }
  }

  sleep(1);
}

export function handleSummary(data) {
  return generateSummaryOutputs(
    data,
    `search-${scenarioName}`,
    `Search Test (${scenarioName})`
  );
}
