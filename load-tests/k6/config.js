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

// 테스트 데이터 로드 (JSON 파일에서)
const usersData = JSON.parse(open('./data/users.json'));
const keywordsData = JSON.parse(open('./data/keywords.json'));
const restaurantsData = JSON.parse(open('./data/restaurants.json'));

// 테스트 사용자 풀
export const TEST_USER_POOL = usersData;

// 테스트 사용자 계정 (테스트용 고정 계정 - 하위 호환성)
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

// 테스트 레스토랑 풀
export const TEST_RESTAURANTS = restaurantsData;

// 검색 키워드 데이터
export const KEYWORDS_DATA = keywordsData;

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
  http_req_duration: ['p(50)<100', 'p(95)<200', 'p(99)<500'],
  http_req_failed: ['rate<0.01'],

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
      { duration: '2m', target: 50 }, // 2분간 50 VUs까지 증가
      { duration: '5m', target: 50 }, // 5분간 50 VUs 유지
      { duration: '2m', target: 0 }, // 2분간 종료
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
      { duration: '30s', target: 200 }, // 급격한 증가
      { duration: '1m', target: 200 },
      { duration: '30s', target: 10 }, // 급격한 감소
      { duration: '1m', target: 10 },
    ],
  },
};

/**
 * 환경 변수에서 시나리오 선택
 * 사용법: k6 run --env SCENARIO=smoke scenarios/login.js
 */
export function getSelectedScenario(defaultScenario = 'load') {
  const scenarioName = __ENV.SCENARIO || defaultScenario;
  if (!SCENARIOS[scenarioName]) {
    console.warn(
      `Unknown scenario: ${scenarioName}, using default: ${defaultScenario}`
    );
    return SCENARIOS[defaultScenario];
  }
  return SCENARIOS[scenarioName];
}

/**
 * 시나리오 이름 가져오기
 */
export function getScenarioName() {
  return __ENV.SCENARIO || 'load';
}

// 랜덤 위치 좌표 생성 (서울 근처)
export function randomLocation() {
  const baseLat = 37.5665;
  const baseLng = 126.978;
  const variance = 0.1;

  return {
    lat: baseLat + (Math.random() - 0.5) * variance,
    lng: baseLng + (Math.random() - 0.5) * variance,
    radius: Math.floor(Math.random() * 2000) + 500, // 500-2500m
  };
}

// 랜덤 검색어 (기존 - 하위 호환성)
export const SEARCH_KEYWORDS = [
  '한식',
  '일식',
  '중식',
  '양식',
  '분식',
  '카페',
  '디저트',
  '치킨',
  '피자',
  '햄버거',
  '맛집',
  '강남',
  '홍대',
  '이태원',
  '명동',
];

export function randomSearchKeyword() {
  return SEARCH_KEYWORDS[Math.floor(Math.random() * SEARCH_KEYWORDS.length)];
}

/**
 * 확장된 검색 키워드 선택
 * 카테고리, 위치, 복합 키워드 중 랜덤 선택
 */
export function randomExtendedKeyword() {
  const type = Math.random();
  if (type < 0.3) {
    // 30%: 카테고리
    return KEYWORDS_DATA.categories[
      Math.floor(Math.random() * KEYWORDS_DATA.categories.length)
    ];
  } else if (type < 0.6) {
    // 30%: 위치
    return KEYWORDS_DATA.locations[
      Math.floor(Math.random() * KEYWORDS_DATA.locations.length)
    ];
  } else if (type < 0.85) {
    // 25%: 복합 키워드
    return KEYWORDS_DATA.combined[
      Math.floor(Math.random() * KEYWORDS_DATA.combined.length)
    ];
  } else {
    // 15%: 일반 키워드
    return KEYWORDS_DATA.keywords[
      Math.floor(Math.random() * KEYWORDS_DATA.keywords.length)
    ];
  }
}

/**
 * 랜덤 테스트 사용자 선택
 */
export function randomTestUser() {
  return TEST_USER_POOL[Math.floor(Math.random() * TEST_USER_POOL.length)];
}

/**
 * 랜덤 테스트 레스토랑 선택
 */
export function randomTestRestaurant() {
  return TEST_RESTAURANTS[Math.floor(Math.random() * TEST_RESTAURANTS.length)];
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

/**
 * Rate Limiting 응답 처리
 * 429 응답 시 재시도 로직
 */
export function handleRateLimitResponse(res, retryCallback, maxRetries = 3) {
  if (res.status === 429) {
    const retryAfter = parseInt(res.headers['Retry-After'] || '1', 10);
    console.warn(`Rate limited. Retry after ${retryAfter}s`);

    // 메트릭에 Rate Limit 발생 기록 (별도 처리 필요 시)
    return {
      rateLimited: true,
      retryAfter: retryAfter,
    };
  }

  return {
    rateLimited: false,
    retryAfter: 0,
  };
}

/**
 * 요청 재시도 래퍼 (Rate Limiting 대응)
 */
export function withRetry(requestFn, maxRetries = 3, baseDelay = 1) {
  let lastResponse = null;
  let retries = 0;

  while (retries < maxRetries) {
    lastResponse = requestFn();

    if (lastResponse.status !== 429) {
      return lastResponse;
    }

    retries++;
    const retryAfter =
      parseInt(lastResponse.headers['Retry-After'] || String(baseDelay), 10) *
      1000;
    console.warn(`Rate limited, retry ${retries}/${maxRetries}`);

    // k6의 sleep은 초 단위
    // eslint-disable-next-line no-undef
    sleep(retryAfter / 1000);
  }

  return lastResponse;
}

// 에러 로깅
export function logError(scenario, error) {
  console.error(`[${scenario}] Error: ${error.message || error}`);
}
