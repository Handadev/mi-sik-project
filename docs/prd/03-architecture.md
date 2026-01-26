# 3. 시스템 아키텍처

## 3.1 서비스 구조

```
┌─────────────────────────────────────────────────────────────────────────┐
│                              Client Layer                                │
│                                                                          │
│  ┌────────────────────────────┐  ┌────────────────────────────────┐    │
│  │    me-sik-front-service     │  │    admin-front-service         │    │
│  │      (사용자 웹)            │  │    (관리자 웹)                  │    │
│  │                            │  │                                │    │
│  │  - SSR/SSG 페이지 렌더링    │  │  - 관리자 대시보드              │    │
│  │  - Naver Maps 통합         │  │  - AI 통계 질의 인터페이스      │    │
│  │  - 반응형 UI               │  │  - 동적 차트 렌더링             │    │
│  │  - 맛집 검색/리뷰          │  │  - 사용자/콘텐츠 관리           │    │
│  └────────────────────────────┘  └────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                             Gateway Layer                                │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                    gateway-service                               │   │
│  │  - 요청 라우팅                                                    │   │
│  │  - 인증/인가 필터                                                  │   │
│  │  - Rate Limiting                                                 │   │
│  │  - 로드 밸런싱                                                    │   │
│  └─────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                    ┌───────────────┼───────────────┐
                    ▼               ▼               ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                            Service Layer                                 │
│                                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                  │
│  │ user-service │  │ restaurant-  │  │ review-      │                  │
│  │              │  │ service      │  │ service      │                  │
│  │ - 회원가입    │  │              │  │              │                  │
│  │ - 로그인     │  │ - 맛집 CRUD   │  │ - 리뷰 CRUD  │                  │
│  │ - 프로필     │  │ - 검색/필터   │  │ - 평점 집계  │                  │
│  │ - 즐겨찾기   │  │ - 위치 기반   │  │ - 이미지     │                  │
│  └──────────────┘  └──────────────┘  └──────────────┘                  │
│                                                                          │
│  ┌──────────────┐  ┌────────────────────────────────┐                  │
│  │ admin-       │  │ admin-statistics-agent-service │                  │
│  │ service      │  │                                │                  │
│  │              │  │ - AI 기반 통계 분석             │                  │
│  │ - 사용자관리  │  │ - 트렌드 분석                  │                  │
│  │ - 콘텐츠관리  │  │ - 추천 알고리즘                │                  │
│  │ - 신고처리    │  │ - 리포트 생성                  │                  │
│  └──────────────┘  └────────────────────────────────┘                  │
│                                                                          │
│  ┌──────────────────────────────────────────────────────┐              │
│  │             crawling-service (MVC)                   │              │
│  │                                                      │              │
│  │  - Playwright 크롤링 (블루리본, 식신, 미슐랭)         │              │
│  │  - 데이터 변환/정제 (CP별 Converter)                 │              │
│  │  - 중복 감지 (Redis Geo + 문자열 유사도)             │              │
│  │  - 데이터 병합 및 적재                               │              │
│  │  - 배치 스케줄링 (Spring Batch)                      │              │
│  └──────────────────────────────────────────────────────┘              │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                             Data Layer                                   │
│                                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                  │
│  │   MariaDB    │  │   MongoDB    │  │    Valkey    │                  │
│  │              │  │              │  │              │                  │
│  │ - Users      │  │ - Restaurant │  │ - Session    │                  │
│  │ - Reviews    │  │   Details    │  │ - Cache      │                  │
│  │ - Favorites  │  │ - Menus      │  │ - Raw Crawl  │                  │
│  │ - Auth       │  │ - Images     │  │ - Search     │                  │
│  └──────────────┘  └──────────────┘  └──────────────┘                  │
└─────────────────────────────────────────────────────────────────────────┘
```

## 3.2 서비스 간 통신 (gRPC)

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         gRPC 통신 구조                                   │
│                                                                          │
│  ┌──────────────┐      gRPC (HTTP/2)      ┌──────────────┐             │
│  │ admin-stats  │ ◄──────────────────────► │ review-     │             │
│  │ agent-service│                          │ service     │             │
│  └──────────────┘                          └──────────────┘             │
│         │                                         ▲                     │
│         │ gRPC                                    │ gRPC                │
│         ▼                                         │                     │
│  ┌──────────────┐      gRPC (HTTP/2)      ┌──────────────┐             │
│  │ restaurant-  │ ◄──────────────────────► │ user-       │             │
│  │ service      │                          │ service     │             │
│  └──────────────┘                          └──────────────┘             │
└─────────────────────────────────────────────────────────────────────────┘
```

**gRPC 적용 이점**
| 항목 | 설명 |
|------|------|
| 성능 | HTTP/2 기반 바이너리 프로토콜로 REST 대비 빠른 통신 |
| 타입 안전성 | Protocol Buffers로 스키마 정의, 컴파일 타임 검증 |
| 스트리밍 | 양방향 스트리밍 지원 (실시간 데이터 처리) |
| 코드 생성 | .proto 파일에서 클라이언트/서버 코드 자동 생성 |

**Proto 파일 구조 예시**
```
proto/
├── common/
│   └── pagination.proto       # 공통 페이지네이션
├── restaurant/
│   └── restaurant.proto       # 레스토랑 서비스 정의
├── review/
│   └── review.proto           # 리뷰 서비스 정의
├── user/
│   └── user.proto             # 사용자 서비스 정의
└── statistics/
    └── statistics.proto       # 통계 서비스 정의
```

**Proto 파일 예시 (review.proto)**
```protobuf
syntax = "proto3";

package matzip.review;

option java_multiple_files = true;
option java_package = "com.matzip.review.grpc";

service ReviewService {
  rpc GetReviewCountByRestaurant(ReviewCountRequest) returns (ReviewCountResponse);
  rpc GetReviewsByRestaurant(ReviewListRequest) returns (stream Review);
  rpc GetTopReviewedRestaurants(TopRestaurantsRequest) returns (TopRestaurantsResponse);
}

message ReviewCountRequest {
  string restaurant_id = 1;
  string period = 2;  // "this_month", "last_month"
}

message ReviewCountResponse {
  string restaurant_id = 1;
  int32 count = 2;
  double average_rating = 3;
}

message TopRestaurantsRequest {
  string period = 1;
  int32 limit = 2;
  string category = 3;
}

message TopRestaurantsResponse {
  repeated RestaurantReviewStats restaurants = 1;
}

message RestaurantReviewStats {
  string restaurant_id = 1;
  string name = 2;
  int32 review_count = 3;
  double average_rating = 4;
}
```

## 3.3 서비스별 상세

### 3.3.1 gateway-service
| 기능 | 설명 |
|------|------|
| 라우팅 | 요청 URL 기반 서비스 라우팅 |
| 인증 필터 | JWT 토큰 검증 |
| Rate Limiting | API 호출 제한 |
| CORS | Cross-Origin 설정 |
| 로깅 | 요청/응답 로깅 |

### 3.3.2 user-service
| 기능 | 설명 |
|------|------|
| 회원가입 | 이메일/소셜 로그인 |
| 인증 | JWT 발급/갱신 |
| 프로필 | 사용자 정보 관리 |
| 즐겨찾기 | 맛집 즐겨찾기 관리 |
| 팔로우 | 사용자 간 팔로우 |

### 3.3.3 restaurant-service
| 기능 | 설명 |
|------|------|
| 맛집 조회 | 상세 정보 조회 |
| 위치 검색 | 좌표 기반 주변 맛집 검색 |
| 필터링 | 카테고리, 가격대, 평점 필터 |
| 검색 | 키워드 기반 검색 |
| 메뉴 관리 | 메뉴 정보 CRUD |

### 3.3.4 review-service
| 기능 | 설명 |
|------|------|
| 리뷰 CRUD | 리뷰 작성/수정/삭제 |
| 평점 | 별점 시스템 (1-5) |
| 이미지 | 리뷰 이미지 업로드 |
| 좋아요 | 리뷰 좋아요 기능 |
| 신고 | 부적절 리뷰 신고 |

### 3.3.5 admin-service
| 기능 | 설명 |
|------|------|
| 관리자 인증 | 이메일 가입 + Google OTP 2차 인증 |
| 대시보드 | 서비스 현황 모니터링 |
| 사용자 관리 | 사용자 조회/정지/삭제 |
| 콘텐츠 관리 | 맛집/리뷰 관리 |
| 신고 처리 | 신고 내역 처리 |

**관리자 인증 흐름 (이메일 + Google OTP)**
```
┌─────────────────────────────────────────────────────────────────────────┐
│                        관리자 인증 프로세스                              │
│                                                                          │
│  ┌─────────────────────────────────────────────────────────────────┐    │
│  │ 1️⃣ 회원가입 (최초 1회)                                           │    │
│  │   - 이메일 + 비밀번호 입력                                        │    │
│  │   - 이메일 인증 (인증 링크 발송)                                  │    │
│  │   - OTP 등록 (QR코드 스캔 → Google Authenticator 등록)            │    │
│  └─────────────────────────────────────────────────────────────────┘    │
│                                                                          │
│  ┌─────────────────────────────────────────────────────────────────┐    │
│  │ 2️⃣ 로그인 (매 접속 시)                                           │    │
│  │   Step 1: 이메일 + 비밀번호 입력                                  │    │
│  │                    │                                              │    │
│  │                    ▼                                              │    │
│  │   Step 2: Google OTP 6자리 입력 (30초마다 갱신)                   │    │
│  │                    │                                              │    │
│  │                    ▼                                              │    │
│  │   Step 3: JWT 토큰 발급 (Access + Refresh)                        │    │
│  └─────────────────────────────────────────────────────────────────┘    │
│                                                                          │
│  ┌─────────────────────────────────────────────────────────────────┐    │
│  │ 3️⃣ OTP 복구 (분실 시)                                            │    │
│  │   - 등록된 이메일로 복구 링크 발송                                 │    │
│  │   - 본인 확인 후 OTP 재등록                                       │    │
│  └─────────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────┘
```

**사용 라이브러리**
| 라이브러리 | 용도 |
|-----------|------|
| GoogleAuth (Java) | TOTP 생성/검증 |
| java-otp | OTP Secret 생성 |
| ZXing | QR코드 생성 |

### 3.3.6 admin-statistics-agent-service
| 기능 | 설명 |
|------|------|
| 자연어 통계 질의 | 자연어 입력 → AI 분석 → 차트 생성 |
| 통계 분석 | 방문자, 리뷰, 검색어 통계 |
| 트렌드 | 인기 맛집, 카테고리 트렌드 |
| AI 추천 | 사용자 맞춤 추천 알고리즘 |
| 리포트 | 주간/월간 리포트 생성 |

#### AI 기반 자연어 통계 시스템 (핵심 기능)

관리자가 자연어로 통계 요청을 입력하면, Claude API를 활용하여 자동으로 데이터를 조회하고 차트를 생성하는 시스템입니다.

**처리 흐름**
```
┌─────────────────────────────────────────────────────────────────────────┐
│                        admin-front-service                              │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │  💬 "이번달 리뷰가 많이 달린 음식점 10개를 그래프로 보여줘"         │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │              📊 동적 차트 렌더러 (Recharts/ECharts)               │   │
│  │              ← chartSpec JSON을 받아 렌더링                       │   │
│  └─────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                   admin-statistics-agent-service                        │
│                                                                         │
│  ┌───────────────────────────────────────────────────────────────────┐ │
│  │ 1️⃣ Claude API 호출 (Tool Use / Function Calling)                  │ │
│  │                                                                   │ │
│  │  System Prompt:                                                   │ │
│  │  "당신은 데이터 분석 에이전트입니다. 사용자의 요청을 분석하여      │ │
│  │   적절한 도구를 호출하고, 결과를 차트 스펙으로 변환하세요."        │ │
│  │                                                                   │ │
│  │  Available Tools:                                                 │ │
│  │  - getReviewStatsByRestaurant(period, sortBy, limit)             │ │
│  │  - getRestaurantRanking(metric, period, category, limit)         │ │
│  │  - getUserActivityStats(period, groupBy)                         │ │
│  │  - getCategoryDistribution(period)                               │ │
│  │  - getSearchKeywordTrends(period, limit)                         │ │
│  │  - getTimeSeriesData(metric, startDate, endDate, interval)       │ │
│  └───────────────────────────────────────────────────────────────────┘ │
│                                    │                                    │
│                                    ▼                                    │
│  ┌───────────────────────────────────────────────────────────────────┐ │
│  │ 2️⃣ Claude가 Tool 선택 및 파라미터 결정                            │ │
│  │                                                                   │ │
│  │  → tool_use: "getRestaurantRanking"                              │ │
│  │  → params: {                                                      │ │
│  │      metric: "review_count",                                      │ │
│  │      period: "2025-01",                                          │ │
│  │      limit: 10                                                    │ │
│  │    }                                                              │ │
│  └───────────────────────────────────────────────────────────────────┘ │
│                                    │                                    │
│                                    ▼                                    │
│  ┌───────────────────────────────────────────────────────────────────┐ │
│  │ 3️⃣ 내부 서비스 호출 (gRPC)                                        │ │
│  │                                                                   │ │
│  │  → review-service: 리뷰 수 집계                                   │ │
│  │  → restaurant-service: 음식점 정보 조회                           │ │
│  └───────────────────────────────────────────────────────────────────┘ │
│                                    │                                    │
│                                    ▼                                    │
│  ┌───────────────────────────────────────────────────────────────────┐ │
│  │ 4️⃣ Claude가 결과를 차트 스펙으로 변환                             │ │
│  │                                                                   │ │
│  │  {                                                                │ │
│  │    "chartType": "bar",                                           │ │
│  │    "title": "2025년 1월 리뷰 많은 음식점 TOP 10",                 │ │
│  │    "data": {                                                      │ │
│  │      "labels": ["맛집A", "맛집B", "맛집C", ...],                  │ │
│  │      "datasets": [{                                               │ │
│  │        "label": "리뷰 수",                                        │ │
│  │        "data": [156, 142, 128, ...]                              │ │
│  │      }]                                                           │ │
│  │    },                                                             │ │
│  │    "options": {                                                   │ │
│  │      "indexAxis": "y",                                           │ │
│  │      "responsive": true                                          │ │
│  │    }                                                              │ │
│  │  }                                                                │ │
│  └───────────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────────────┘
```

**지원하는 질의 유형 예시**
| 질의 예시 | 생성 차트 |
|----------|----------|
| "이번달 리뷰가 많이 달린 음식점 10개" | 가로 막대 차트 |
| "최근 6개월 신규 가입자 추이" | 라인 차트 |
| "카테고리별 음식점 분포" | 파이/도넛 차트 |
| "요일별 리뷰 작성 패턴" | 막대 차트 |
| "평점 4.5 이상 음식점의 지역별 분포" | 지역 히트맵 |
| "이번주 인기 검색어 TOP 20" | 워드 클라우드 |

**사전 정의 Tool 목록**
```java
// 레스토랑 순위 조회
@Tool(name = "getRestaurantRanking",
      description = "음식점을 특정 지표로 순위 조회")
RestaurantRankingResult getRestaurantRanking(
    @Param("metric") String metric,      // review_count, rating, favorite_count, view_count
    @Param("period") String period,      // this_month, last_month, this_week, 2025-01
    @Param("category") String category,  // 한식, 중식, null (전체)
    @Param("limit") int limit            // 1-100
);

// 리뷰 통계 조회
@Tool(name = "getReviewStats",
      description = "리뷰 관련 통계 조회")
ReviewStatsResult getReviewStats(
    @Param("period") String period,
    @Param("groupBy") String groupBy,    // restaurant, user, category, date
    @Param("sortBy") String sortBy,      // count, rating
    @Param("limit") int limit
);

// 시계열 데이터 조회
@Tool(name = "getTimeSeriesData",
      description = "시간에 따른 지표 변화 조회")
TimeSeriesResult getTimeSeriesData(
    @Param("metric") String metric,      // new_users, reviews, page_views
    @Param("startDate") String startDate,
    @Param("endDate") String endDate,
    @Param("interval") String interval   // day, week, month
);

// 카테고리 분포 조회
@Tool(name = "getCategoryDistribution",
      description = "음식점 카테고리별 분포")
CategoryDistResult getCategoryDistribution(
    @Param("period") String period,
    @Param("metric") String metric       // count, review_count, avg_rating
);

// 검색어 트렌드 조회
@Tool(name = "getSearchKeywordTrends",
      description = "인기 검색어 및 트렌드")
SearchTrendsResult getSearchKeywordTrends(
    @Param("period") String period,
    @Param("limit") int limit
);

// 사용자 활동 통계
@Tool(name = "getUserActivityStats",
      description = "사용자 활동 통계 조회")
UserActivityResult getUserActivityStats(
    @Param("period") String period,
    @Param("groupBy") String groupBy,    // hour, day_of_week, date
    @Param("activityType") String type   // review, login, search, favorite
);
```

**보안 설계**
| 항목 | 구현 방식 |
|------|----------|
| SQL Injection 방지 | Tool 기반 접근 (직접 SQL 실행 X) |
| 권한 검증 | 관리자 역할별 접근 가능 Tool 제한 |
| Rate Limiting | 관리자당 분당 10회 질의 제한 |
| 쿼리 타임아웃 | 5초 이상 쿼리 자동 취소 |
| 감사 로그 | 모든 AI 질의 내역 기록 |

**응답 시간 최적화**
| 단계 | 예상 시간 | 최적화 방법 |
|------|----------|------------|
| Claude API 호출 | 1-2초 | 스트리밍 응답 |
| 데이터 조회 | 0.5-1초 | 인덱스, 캐시 활용 |
| 차트 스펙 생성 | 0.3초 | 템플릿 캐싱 |
| 프론트 렌더링 | 0.2초 | React 최적화 |
| **총합** | **2-4초** | 로딩 스피너 표시 |

### 3.3.7 crawling-service (크롤링 + 데이터 처리)
| 기능 | 설명 |
|------|------|
| 크롤링 | Playwright 기반 외부 플랫폼 맛집 정보 수집 |
| 데이터 동기화 | temp → 본 컬렉션 동기화 (upsert/delete) |
| 데이터 변환 | CP별 Converter로 Restaurant 형식 변환 |
| 중복 감지 | Redis Geospatial + 문자열 유사도 기반 |
| 데이터 병합 | Null-fill 방식으로 필드 병합 |
| 스케줄링 | Spring Batch 기반 배치 작업 스케줄링 |

> **Note**: crawling-service는 Spring MVC 기반으로, 크롤링부터 데이터 처리/병합까지 모든 기능을 단일 서비스에서 처리합니다.

**크롤링 대상 플랫폼**
| 플랫폼 | 특징 | 컬렉션명 | 우선순위 |
|--------|------|----------|----------|
| 블루리본 | 한국 맛집 전문, 상세 정보 풍부 | blueRibbon_temp | 높음 |
| 식신 | 국내 맛집 플랫폼, 지역별 맛집 정보 | sikSin_temp | 높음 |
| 미슐랭 가이드 | 글로벌 권위, 평점 신뢰도 높음 | michelin_temp | 높음 |

**데이터 처리 파이프라인**
```
┌─────────────────────────────────────────────────────────────────────────┐
│                crawling-service 데이터 처리 파이프라인                    │
│                                                                          │
│  ┌─────────────────────────────────────────────────────────────────┐    │
│  │ 1️⃣ Playwright 크롤링                                            │    │
│  │                                                                  │    │
│  │   ┌──────────┐    ┌──────────┐    ┌──────────┐                 │    │
│  │   │ 블루리본  │    │  식신    │    │ 미슐랭   │                 │    │
│  │   │ 크롤러   │    │ 크롤러   │    │ 크롤러   │                 │    │
│  │   └────┬─────┘    └────┬─────┘    └────┬─────┘                 │    │
│  │        │               │               │                        │    │
│  │        ▼               ▼               ▼                        │    │
│  │   ┌──────────────────────────────────────────────────────┐     │    │
│  │   │              MongoDB (temp 컬렉션)                    │     │    │
│  │   │  blueRibbon_temp │ sikSin_temp │ michelin_temp       │     │    │
│  │   └──────────────────────────────────────────────────────┘     │    │
│  └─────────────────────────────────────────────────────────────────┘    │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐    │
│  │ 2️⃣ CP 컬렉션 동기화 (POST /api/v1/data-set/set-{cp})            │    │
│  │   - temp 컬렉션의 신규 데이터 조회                               │    │
│  │   - 기존 컬렉션과 비교 (추가/삭제 판별)                          │    │
│  │   - Bulk upsert (배치 1000개)                                   │    │
│  │   - 삭제된 데이터 제거                                           │    │
│  └─────────────────────────────────────────────────────────────────┘    │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐    │
│  │ 3️⃣ Restaurant 변환 (POST /api/v1/data-set/{cp}/set-restaurant)  │    │
│  │   - CP별 Converter로 표준 Restaurant 형식 변환                   │    │
│  │   - BlueRibbonConverter / SikSinConverter / MichelinConverter   │    │
│  │   - H3 인덱스 생성 (해상도 5~8)                                  │    │
│  └─────────────────────────────────────────────────────────────────┘    │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐    │
│  │ 4️⃣ 중복 감지 (3단계 필터링)                                      │    │
│  │                                                                  │    │
│  │   Step 1: Redis Geospatial 조회                                 │    │
│  │           반경 100m 이내 기존 레스토랑 검색                       │    │
│  │                    │                                             │    │
│  │                    ├─ 없음 → 신규 INSERT                         │    │
│  │                    ▼                                             │    │
│  │   Step 2: 이름 유사도 검사 (JaroWinkler ≥ 0.75)                  │    │
│  │           예: "봉래헌" vs "봉래헌 메이필드호텔" → 0.831 ✓         │    │
│  │                    │                                             │    │
│  │                    ├─ 미달 → 신규 INSERT                         │    │
│  │                    ▼                                             │    │
│  │   Step 3: 주소 정규화 후 유사도 검사                             │    │
│  │           3-1. 주소 정규화 (도로명 + 건물번호까지 추출)           │    │
│  │                "서울 강서구 방화대로 94 메이필드호텔 봉래헌"      │    │
│  │                → "서울 강서구 방화대로 94"                        │    │
│  │           3-2. NormalizedLevenshtein ≥ 0.90                      │    │
│  │                    │                                             │    │
│  │                    ├─ 미달 → 신규 INSERT                         │    │
│  │                    ▼                                             │    │
│  │           모두 만족 → 기존 레스토랑 UPDATE (병합)                 │    │
│  └─────────────────────────────────────────────────────────────────┘    │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐    │
│  │ 5️⃣ 데이터 병합 (Null-fill 방식)                                  │    │
│  │                                                                  │    │
│  │   ┌─────────────────────────────────────────────────────────┐   │    │
│  │   │ 필드           │ 병합 전략                              │   │    │
│  │   │────────────────│─────────────────────────────────────────│   │    │
│  │   │ cpId           │ 각 CP ID 개별 저장 (최대 3개)           │   │    │
│  │   │ score          │ CP별 점수 개별 저장                     │   │    │
│  │   │ menu           │ CP별 메뉴 정보 개별 저장                │   │    │
│  │   │ site           │ CP별 사이트 URL 개별 저장               │   │    │
│  │   │ name/address   │ 먼저 값이 있는 CP 데이터 사용           │   │    │
│  │   │ phone          │ null이면 다른 CP 데이터로 채움          │   │    │
│  │   │ foodTypes      │ 모든 CP의 음식 종류 합집합              │   │    │
│  │   │ parkingYn      │ null이면 다른 CP 데이터로 채움          │   │    │
│  │   └─────────────────────────────────────────────────────────┘   │    │
│  └─────────────────────────────────────────────────────────────────┘    │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐    │
│  │ 6️⃣ Redis Geospatial 갱신 (POST /api/v1/data-set/set-geo)        │    │
│  │   - Key: "restaurantsGeo"                                       │    │
│  │   - Member: {id, name, address} JSON                            │    │
│  │   - Point: (longitude, latitude)                                │    │
│  └─────────────────────────────────────────────────────────────────┘    │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐    │
│  │                         Data Layer                               │    │
│  │                                                                  │    │
│  │   ┌─────────────────────────────────────────────────────────┐   │    │
│  │   │                  MongoDB (restaurant)                    │   │    │
│  │   │                                                          │   │    │
│  │   │  {                                                       │   │    │
│  │   │    _id: "uuid-xxx",                                      │   │    │
│  │   │    cpId: { blueRibbonId, sikSinId, michelinId },        │   │    │
│  │   │    name: "무니",                                         │   │    │
│  │   │    address: "서울특별시 강남구 도산대로72길 16",          │   │    │
│  │   │    coordinates: { type: "Point", coordinates: [...] },   │   │    │
│  │   │    score: { blueRibbonScore, sikSinScore, michelinScore },│   │    │
│  │   │    h3Index: { resFive, resSix, resSeven, resEight },    │   │    │
│  │   │    createdAt, updatedAt                                  │   │    │
│  │   │  }                                                       │   │    │
│  │   └─────────────────────────────────────────────────────────┘   │    │
│  │                                                                  │    │
│  │   ┌─────────────────────────────────────────────────────────┐   │    │
│  │   │              Valkey (Redis Geospatial)                   │   │    │
│  │   │  Key: "restaurantsGeo"                                   │   │    │
│  │   │  Members: [{id, name, address} → Point, ...]            │   │    │
│  │   └─────────────────────────────────────────────────────────┘   │    │
│  └─────────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────┘
```

**수동 병합 API (MergeDataController)**
```
POST /api/v1/merge-data/merge-restaurant-data
{
  "surviveRestaurantId": "uuid-xxx",    // 남길 레스토랑 ID
  "obsoleteRestaurantId": "uuid-yyy"    // 삭제할 레스토랑 ID
}
```
- 중복 감지에서 누락된 동일 레스토랑을 관리자가 수동으로 병합
- surviveRestaurant에 obsoleteRestaurant의 CP 정보 병합
- MongoDB + Redis에서 obsoleteRestaurant 삭제

**주소 정규화 로직 (AddressNormalizer)**

도로명 주소에서 핵심 부분(도로명 + 건물번호)만 추출하여 비교 정확도를 높입니다.

```java
public class AddressNormalizer {
    // 도로명 주소 패턴: ~로/~길 + 건물번호까지 추출
    private static final Pattern ROAD_ADDRESS_PATTERN =
        Pattern.compile("^(.+[로길]\\s*\\d+(?:-\\d+)?)");

    public static String normalize(String address) {
        if (address == null) return "";

        // 공백 정규화
        String normalized = address.trim().replaceAll("\\s+", " ");

        // 도로명 + 건물번호까지만 추출
        Matcher matcher = ROAD_ADDRESS_PATTERN.matcher(normalized);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return normalized;
    }
}
```

**주소 정규화 예시**
| 원본 주소 | 정규화 결과 |
|----------|------------|
| 서울특별시 강서구 방화대로 94 메이필드호텔 봉래헌 | 서울특별시 강서구 방화대로 94 |
| 서울특별시 강서구 방화대로 94 | 서울특별시 강서구 방화대로 94 |
| 서울 강남구 도산대로72길 16 지하1층 | 서울 강남구 도산대로72길 16 |
| 부산 해운대구 마린시티2로 38 1층 무니 | 부산 해운대구 마린시티2로 38 |

**Playwright 적용 (crawling-service)**
| 항목 | 설명 |
|------|------|
| 브라우저 지원 | Chromium, Firefox, WebKit |
| 헤드리스 모드 | 서버 환경에서 UI 없이 실행 |
| 자동 대기 | 요소 로딩 자동 대기 (명시적 sleep 불필요) |
| 네트워크 제어 | 요청/응답 가로채기, 모킹 가능 |
| 스크린샷/PDF | 페이지 캡처 기능 |

```java
// Playwright 크롤링 예시
try (Playwright playwright = Playwright.create()) {
    Browser browser = playwright.chromium().launch(
        new BrowserType.LaunchOptions().setHeadless(true)
    );
    Page page = browser.newPage();

    page.navigate("https://example.com/restaurant/123");
    page.waitForSelector(".restaurant-info");

    String name = page.locator(".restaurant-name").textContent();
    String address = page.locator(".address").textContent();
    List<String> menus = page.locator(".menu-item")
        .allTextContents();

    // 데이터 저장 로직...
}
```

### 3.3.8 me-sik-front-service (사용자 프론트엔드)
| 기능 | 설명 |
|------|------|
| 지도 뷰 | 위치 기반 맛집 지도 표시 |
| 검색 | 키워드/필터 기반 검색 |
| 상세 조회 | 맛집 상세 정보, 메뉴, 리뷰 |
| 리뷰 작성 | 별점, 텍스트, 이미지 리뷰 |
| 마이페이지 | 프로필, 즐겨찾기, 내 리뷰 |

### 3.3.9 admin-front-service (관리자 프론트엔드)
| 기능 | 설명 |
|------|------|
| 대시보드 | 서비스 현황 요약 |
| AI 통계 질의 | 자연어로 통계 질의 및 차트 생성 |
| 사용자 관리 | 사용자 조회/정지/삭제 |
| 콘텐츠 관리 | 맛집/리뷰 관리 |
| 신고 처리 | 신고 내역 처리 |

#### AI 통계 질의 UI 구성

```
┌────────────────────────────────────────────────────────────────────────┐
│  📊 AI 통계 분석                                           관리자님 👤  │
├────────────────────────────────────────────────────────────────────────┤
│                                                                        │
│  ┌────────────────────────────────────────────────────────────────┐   │
│  │ 💬 무엇이 궁금하신가요?                                         │   │
│  │                                                                │   │
│  │ ┌────────────────────────────────────────────────────────────┐ │   │
│  │ │ 이번달 리뷰가 많이 달린 음식점 10개를 그래프로 보여줘       │ │   │
│  │ └────────────────────────────────────────────────────────────┘ │   │
│  │                                                    [분석하기] │   │
│  └────────────────────────────────────────────────────────────────┘   │
│                                                                        │
│  ┌─ 추천 질문 ─────────────────────────────────────────────────────┐   │
│  │ • 최근 일주일 신규 가입자 수 추이                               │   │
│  │ • 카테고리별 음식점 분포                                        │   │
│  │ • 이번달 평점 4.5 이상 음식점 목록                              │   │
│  └────────────────────────────────────────────────────────────────┘   │
│                                                                        │
│  ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━  │
│                                                                        │
│  ┌─ 분석 결과 ─────────────────────────────────────────────────────┐   │
│  │                                                                │   │
│  │  📈 2025년 1월 리뷰 많은 음식점 TOP 10                         │   │
│  │                                                                │   │
│  │  맛집A  ████████████████████████████████████  156              │   │
│  │  맛집B  ██████████████████████████████████    142              │   │
│  │  맛집C  ████████████████████████████████      128              │   │
│  │  맛집D  ██████████████████████████            98               │   │
│  │  맛집E  ████████████████████████              89               │   │
│  │  ...                                                           │   │
│  │                                                                │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐                     │   │
│  │  │ 📥 다운로드 │  │ 📋 복사   │  │ 🔄 재분석 │                     │   │
│  │  └──────────┘  └──────────┘  └──────────┘                     │   │
│  └────────────────────────────────────────────────────────────────┘   │
│                                                                        │
│  ┌─ 분석 히스토리 ─────────────────────────────────────────────────┐   │
│  │ • 14:32 - 이번달 리뷰가 많이 달린 음식점 10개...              │   │
│  │ • 14:15 - 카테고리별 음식점 분포                               │   │
│  │ • 13:50 - 최근 7일 신규 가입자 추이                            │   │
│  └────────────────────────────────────────────────────────────────┘   │
└────────────────────────────────────────────────────────────────────────┘
```

#### 동적 차트 렌더러 컴포넌트

```tsx
// components/ai-stats/DynamicChart.tsx
interface ChartSpec {
  chartType: 'bar' | 'line' | 'pie' | 'doughnut' | 'radar' | 'heatmap';
  title: string;
  data: {
    labels: string[];
    datasets: Array<{
      label: string;
      data: number[];
      backgroundColor?: string | string[];
    }>;
  };
  options?: Record<string, unknown>;
}

const DynamicChart: React.FC<{ spec: ChartSpec }> = ({ spec }) => {
  switch (spec.chartType) {
    case 'bar':
      return <BarChart data={spec.data} options={spec.options} />;
    case 'line':
      return <LineChart data={spec.data} options={spec.options} />;
    case 'pie':
      return <PieChart data={spec.data} options={spec.options} />;
    case 'doughnut':
      return <DoughnutChart data={spec.data} options={spec.options} />;
    default:
      return <BarChart data={spec.data} options={spec.options} />;
  }
};
```

## 3.4 백엔드 공통 패턴

### 3.4.1 Exception 처리 패턴

모든 백엔드 서비스는 **ErrorCode + BusinessException** 패턴을 사용하여 예외를 처리합니다. 이 패턴은 일관성 있는 에러 응답과 유지보수성을 보장합니다.

**패턴 구조**
```
exception/
├── ErrorCode.java           # 에러 코드 Enum (HttpStatus + 메시지)
├── BusinessException.java   # 통합 비즈니스 예외 클래스
└── GlobalExceptionHandler.java  # 전역 예외 핸들러
```

**ErrorCode Enum**
```java
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Common
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다"),
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "유효하지 않은 요청입니다"),

    // User
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다"),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다"),
    USER_NOT_ACTIVE(HttpStatus.FORBIDDEN, "비활성화된 계정입니다"),

    // Auth
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다"),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "유효하지 않은 토큰입니다"),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "토큰이 만료되었습니다"),

    // Password
    INVALID_PASSWORD(HttpStatus.BAD_REQUEST, "현재 비밀번호가 올바르지 않습니다");

    // Restaurant (restaurant-service에서 정의)
    // RESTAURANT_NOT_FOUND(HttpStatus.NOT_FOUND, "레스토랑을 찾을 수 없습니다"),

    // Review (review-service에서 정의)
    // REVIEW_NOT_FOUND(HttpStatus.NOT_FOUND, "리뷰를 찾을 수 없습니다"),
    // DUPLICATE_REVIEW(HttpStatus.CONFLICT, "이미 리뷰를 작성했습니다"),

    private final HttpStatus status;
    private final String message;
}
```

**BusinessException 클래스**
```java
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    // 커스텀 메시지 지원 (동적 정보 포함 시)
    public BusinessException(ErrorCode errorCode, String customMessage) {
        super(customMessage);
        this.errorCode = errorCode;
    }
}
```

**GlobalExceptionHandler**
```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessException(BusinessException e) {
        ErrorCode errorCode = e.getErrorCode();
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ApiErrorResponse.of(errorCode.name(), e.getMessage()));
    }

    @ExceptionHandler(WebExchangeBindException.class)  // WebFlux
    public ResponseEntity<ApiErrorResponse> handleValidationException(WebExchangeBindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("유효하지 않은 요청입니다");

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.of("VALIDATION_ERROR", message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleException(Exception e) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiErrorResponse.of("INTERNAL_ERROR", "서버 오류가 발생했습니다"));
    }
}
```

**사용 예시**
```java
// 기본 사용
throw new BusinessException(ErrorCode.USER_NOT_FOUND);

// 커스텀 메시지 사용
throw new BusinessException(ErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다: " + userId);

// Reactive (WebFlux)
return Mono.error(new BusinessException(ErrorCode.DUPLICATE_EMAIL));
```

**장점**
| 항목 | 설명 |
|------|------|
| 일관성 | 모든 서비스에서 동일한 에러 응답 형식 |
| 유지보수 | 새 에러 추가 시 Enum 값 1줄 추가 |
| 중앙 관리 | HttpStatus, 에러 코드, 메시지가 한 곳에 정의 |
| 확장성 | 서비스별 ErrorCode 분리 가능 |

**서비스별 ErrorCode 확장**

각 서비스는 공통 ErrorCode를 기반으로 도메인별 에러 코드를 추가 정의합니다.

```java
// restaurant-service의 ErrorCode
public enum ErrorCode {
    // Common (복사 또는 공통 모듈 참조)
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다"),

    // Restaurant Domain
    RESTAURANT_NOT_FOUND(HttpStatus.NOT_FOUND, "레스토랑을 찾을 수 없습니다"),
    INVALID_COORDINATES(HttpStatus.BAD_REQUEST, "유효하지 않은 좌표입니다"),
    SEARCH_RADIUS_TOO_LARGE(HttpStatus.BAD_REQUEST, "검색 반경이 너무 큽니다");

    // ...
}
```
