import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';
import {
  BASE_URL,
  DEFAULT_HEADERS,
  THRESHOLDS,
  SCENARIOS,
  randomLocation,
  randomSearchKeyword,
} from '../config.js';

// 커스텀 메트릭
const searchFailRate = new Rate('search_fail_rate');
const nearbyDuration = new Trend('nearby_duration');
const searchDuration = new Trend('search_duration');
const listDuration = new Trend('list_duration');

export const options = {
  scenarios: {
    search_test: SCENARIOS.load,
  },
  thresholds: {
    ...THRESHOLDS,
    'search_fail_rate': ['rate<0.05'],
    'nearby_duration': ['p(95)<200'],
    'search_duration': ['p(95)<200'],
    'list_duration': ['p(95)<100'],
  },
};

export default function () {
  // 시나리오 1: 레스토랑 목록 조회
  const listRes = http.get(
    `${BASE_URL}/api/v1/restaurants?page=0&size=20`,
    {
      headers: DEFAULT_HEADERS,
      tags: { endpoint: 'restaurants' },
    }
  );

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

  // 시나리오 3: 키워드 검색
  const keyword = randomSearchKeyword();
  const searchRes = http.get(
    `${BASE_URL}/api/v1/restaurants/search?keyword=${encodeURIComponent(keyword)}&page=0&size=20`,
    {
      headers: DEFAULT_HEADERS,
      tags: { endpoint: 'search' },
    }
  );

  const searchCheck = check(searchRes, {
    'search status is 200': (r) => r.status === 200,
    'search response time < 200ms': (r) => r.timings.duration < 200,
  });

  searchDuration.add(searchRes.timings.duration);
  searchFailRate.add(!listCheck || !nearbyCheck || !searchCheck);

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
  return {
    'stdout': textSummary(data),
    'results/search-summary.json': JSON.stringify(data, null, 2),
  };
}

function textSummary(data) {
  const { metrics } = data;
  let output = '\n=== Search Test Summary ===\n\n';

  output += `Total Requests: ${metrics.http_reqs?.values?.count || 0}\n`;
  output += `Failed Requests: ${(metrics.http_req_failed?.values?.rate * 100 || 0).toFixed(2)}%\n`;
  output += `\nDuration by Endpoint:\n`;
  output += `  List P95: ${metrics.list_duration?.values?.['p(95)']?.toFixed(2) || 0}ms\n`;
  output += `  Nearby P95: ${metrics.nearby_duration?.values?.['p(95)']?.toFixed(2) || 0}ms\n`;
  output += `  Search P95: ${metrics.search_duration?.values?.['p(95)']?.toFixed(2) || 0}ms\n`;
  output += `\nSearch Fail Rate: ${(metrics.search_fail_rate?.values?.rate * 100 || 0).toFixed(2)}%\n`;

  return output;
}
