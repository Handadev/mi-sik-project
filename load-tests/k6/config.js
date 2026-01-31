/**
 * k6 부하 테스트 공통 설정
 * Phase 8 성능 최적화 측정을 위한 기본 구성
 */

// 환경별 기본 URL
export const BASE_URLS = {
  local: 'http://localhost:8080',
  dev: 'http://dev-api.matzip.com',
  staging: 'http://staging-api.matzip.com',
};

// 현재 환경 (환경 변수로 오버라이드 가능)
export const BASE_URL = __ENV.BASE_URL || BASE_URLS.local;

// 테스트 사용자 계정 (테스트용 고정 계정)
export const TEST_USERS = {
  regular: {
    email: 'test@example.com',
    password: 'Test123!@#',
  },
  admin: {
    email: 'admin@example.com',
    password: 'Admin123!@#',
  },
};

// HTTP 요청 공통 헤더
export const DEFAULT_HEADERS = {
  'Content-Type': 'application/json',
  Accept: 'application/json',
};

// 인증 헤더 생성
export function authHeader(token) {
  return {
    ...DEFAULT_HEADERS,
    Authorization: `Bearer ${token}`,
  };
}

// 성능 목표 임계값 (thresholds)
export const THRESHOLDS = {
  // 전체 요청
  'http_req_duration': ['p(50)<100', 'p(95)<200', 'p(99)<500'],
  'http_req_failed': ['rate<0.01'],

  // 엔드포인트별 임계값 (태그 사용)
  'http_req_duration{endpoint:login}': ['p(50)<100', 'p(95)<200'],
  'http_req_duration{endpoint:restaurants}': ['p(50)<50', 'p(95)<100'],
  'http_req_duration{endpoint:restaurant_detail}': ['p(50)<30', 'p(95)<80'],
  'http_req_duration{endpoint:nearby}': ['p(50)<100', 'p(95)<200'],
  'http_req_duration{endpoint:search}': ['p(50)<100', 'p(95)<200'],
  'http_req_duration{endpoint:reviews}': ['p(50)<50', 'p(95)<100'],
};

// 부하 테스트 시나리오별 옵션
export const SCENARIOS = {
  // Smoke Test: 기본 기능 검증
  smoke: {
    executor: 'constant-vus',
    vus: 3,
    duration: '1m',
  },

  // Load Test: 정상 부하
  load: {
    executor: 'ramping-vus',
    startVUs: 0,
    stages: [
      { duration: '2m', target: 50 },   // 2분간 50 VUs까지 증가
      { duration: '5m', target: 50 },   // 5분간 50 VUs 유지
      { duration: '2m', target: 0 },    // 2분간 종료
    ],
  },

  // Stress Test: 한계점 테스트
  stress: {
    executor: 'ramping-vus',
    startVUs: 0,
    stages: [
      { duration: '3m', target: 100 },
      { duration: '5m', target: 100 },
      { duration: '3m', target: 200 },
      { duration: '5m', target: 200 },
      { duration: '3m', target: 0 },
    ],
  },

  // Spike Test: 급격한 트래픽
  spike: {
    executor: 'ramping-vus',
    startVUs: 10,
    stages: [
      { duration: '30s', target: 10 },
      { duration: '30s', target: 200 },  // 급격한 증가
      { duration: '1m', target: 200 },
      { duration: '30s', target: 10 },   // 급격한 감소
      { duration: '1m', target: 10 },
    ],
  },
};

// 랜덤 위치 좌표 생성 (서울 근처)
export function randomLocation() {
  const baseLat = 37.5665;
  const baseLng = 126.9780;
  const variance = 0.1;

  return {
    lat: baseLat + (Math.random() - 0.5) * variance,
    lng: baseLng + (Math.random() - 0.5) * variance,
    radius: Math.floor(Math.random() * 2000) + 500, // 500-2500m
  };
}

// 랜덤 검색어
export const SEARCH_KEYWORDS = [
  '한식', '일식', '중식', '양식', '분식',
  '카페', '디저트', '치킨', '피자', '햄버거',
  '맛집', '강남', '홍대', '이태원', '명동',
];

export function randomSearchKeyword() {
  return SEARCH_KEYWORDS[Math.floor(Math.random() * SEARCH_KEYWORDS.length)];
}

// 응답 검증 헬퍼
export function checkResponse(res, expectedStatus = 200) {
  const checks = {
    [`status is ${expectedStatus}`]: (r) => r.status === expectedStatus,
    'response time < 500ms': (r) => r.timings.duration < 500,
  };

  if (expectedStatus === 200) {
    checks['has body'] = (r) => r.body && r.body.length > 0;
  }

  return checks;
}

// 에러 로깅
export function logError(scenario, error) {
  console.error(`[${scenario}] Error: ${error.message || error}`);
}
