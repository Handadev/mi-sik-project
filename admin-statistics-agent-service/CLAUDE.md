# admin-statistics-agent-service CLAUDE.md

## 1. 서비스 개요

| 항목   | 내용                                          |
|------|---------------------------------------------|
| 서비스명 | admin-statistics-agent-service              |
| 역할   | AI 통계 분석 - Claude API Tool Use 기반 자연어 통계 질의 |
| 아키텍처 | Spring WebFlux (Reactive)                   |
| 포트   | 8085 (기본)                                   |

## 2. 기술 스택

| 기술              | 버전    | 용도                    |
|-----------------|-------|-----------------------|
| Java            | 21+   | 메인 언어                 |
| Spring Boot     | 4.0.2 | 애플리케이션 프레임워크          |
| Spring WebFlux  | -     | Reactive 웹 프레임워크      |
| Claude API      | -     | AI 자연어 처리 (Tool Use)  |
| gRPC            | -     | 다른 서비스 데이터 조회 (클라이언트) |
| Project Reactor | -     | Mono/Flux             |

## 3. 디렉토리 구조

```
admin-statistics-agent-service/
├── src/main/java/com/matzip/stats/
│   ├── StatsAgentApplication.java
│   ├── controller/
│   │   ├── StatisticsController.java     # 기본 통계 API
│   │   └── AiStatsController.java        # AI 자연어 통계 API
│   ├── service/
│   │   ├── StatisticsService.java        # 기본 통계 로직
│   │   ├── AiStatsService.java           # AI 질의 처리
│   │   ├── ClaudeApiService.java         # Claude API 연동
│   │   └── ChartSpecService.java         # 차트 스펙 생성
│   ├── tool/                             # Claude Tool 정의
│   │   ├── ToolRegistry.java             # 도구 등록
│   │   ├── GetRestaurantRankingTool.java
│   │   ├── GetReviewStatsTool.java
│   │   ├── GetTimeSeriesDataTool.java
│   │   ├── GetCategoryDistributionTool.java
│   │   ├── GetSearchKeywordTrendsTool.java
│   │   └── GetUserActivityStatsTool.java
│   ├── grpc/
│   │   ├── RestaurantGrpcClient.java     # gRPC 클라이언트
│   │   └── ReviewGrpcClient.java         # gRPC 클라이언트
│   ├── dto/
│   │   ├── request/
│   │   ├── response/
│   │   └── ChartSpec.java                # 차트 스펙 DTO
│   └── config/
│       └── ClaudeConfig.java
├── src/main/resources/
│   └── application.yml
└── src/test/java/
```

## 4. 주요 API

### 4.1 기본 통계 API

| Method | Endpoint                           | 설명       |
|--------|------------------------------------|----------|
| GET    | /api/v1/statistics/overview        | 전체 통계 개요 |
| GET    | /api/v1/statistics/users           | 사용자 통계   |
| GET    | /api/v1/statistics/restaurants     | 레스토랑 통계  |
| GET    | /api/v1/statistics/reviews         | 리뷰 통계    |
| GET    | /api/v1/statistics/trends          | 트렌드 분석   |
| GET    | /api/v1/statistics/search-keywords | 검색어 통계   |
| POST   | /api/v1/statistics/report          | 리포트 생성   |

### 4.2 AI 자연어 통계 API

| Method | Endpoint                         | 설명        |
|--------|----------------------------------|-----------|
| POST   | /api/v1/ai-stats/query           | 자연어 통계 질의 |
| GET    | /api/v1/ai-stats/query/{queryId} | 질의 결과 조회  |
| GET    | /api/v1/ai-stats/history         | 질의 히스토리   |
| GET    | /api/v1/ai-stats/suggestions     | 추천 질문 목록  |

## 5. Claude API Tool Use

### 5.1 시스템 프롬프트

```
당신은 데이터 분석 에이전트입니다. 사용자의 요청을 분석하여
적절한 도구를 호출하고, 결과를 차트 스펙으로 변환하세요.
```

### 5.2 사전 정의 Tool 목록

```java
// 레스토랑 순위 조회
@Tool(name = "getRestaurantRanking",
      description = "음식점을 특정 지표로 순위 조회")
RestaurantRankingResult getRestaurantRanking(
    @Param("metric") String metric,      // review_count, rating, favorite_count
    @Param("period") String period,      // this_month, last_month, this_week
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

## 6. 차트 스펙 (ChartSpec)

### 6.1 지원 차트 유형

| chartType | 용도      | 예시 질의           |
|-----------|---------|-----------------|
| bar       | 순위, 비교  | "리뷰 많은 음식점 10개" |
| line      | 시계열 추이  | "최근 6개월 신규 가입자" |
| pie       | 분포      | "카테고리별 음식점 분포"  |
| doughnut  | 분포 (변형) | "지역별 음식점 비율"    |
| radar     | 다차원 비교  | "음식점 평가 지표"     |
| heatmap   | 패턴 분석   | "요일/시간대별 리뷰 작성" |

### 6.2 ChartSpec 구조

```java
public class ChartSpec {
    private String chartType;        // bar, line, pie, etc.
    private String title;            // 차트 제목
    private ChartData data;          // 데이터
    private Map<String, Object> options;  // 차트 옵션
}

public class ChartData {
    private List<String> labels;     // X축 레이블
    private List<Dataset> datasets;  // 데이터셋
}

public class Dataset {
    private String label;            // 범례 레이블
    private List<Number> data;       // 실제 데이터
    private Object backgroundColor;  // 색상 (String 또는 List)
}
```

## 7. 서비스 간 통신 (gRPC 클라이언트)

### 7.1 연동 서비스

| 서비스                | gRPC 메서드                    | 용도        |
|--------------------|-----------------------------|-----------|
| review-service     | GetReviewCountByRestaurant  | 리뷰 수 집계   |
| review-service     | GetTopReviewedRestaurants   | 리뷰 랭킹     |
| restaurant-service | GetRestaurantsByIds         | 음식점 정보 조회 |
| restaurant-service | GetTopRestaurantsByCategory | 카테고리별 랭킹  |

## 8. 보안 설계

| 항목               | 구현 방식                    |
|------------------|--------------------------|
| SQL Injection 방지 | Tool 기반 접근 (직접 SQL 실행 X) |
| 권한 검증            | 관리자 역할별 접근 가능 Tool 제한    |
| Rate Limiting    | 관리자당 분당 10회 질의 제한        |
| 쿼리 타임아웃          | 5초 이상 쿼리 자동 취소           |
| 감사 로그            | 모든 AI 질의 내역 기록           |

## 9. 응답 시간 최적화

| 단계            | 예상 시간    | 최적화 방법     |
|---------------|----------|------------|
| Claude API 호출 | 1-2초     | 스트리밍 응답    |
| 데이터 조회        | 0.5-1초   | 인덱스, 캐시 활용 |
| 차트 스펙 생성      | 0.3초     | 템플릿 캐싱     |
| **총합**        | **2-4초** | 로딩 스피너 표시  |

## 10. 테스트 규칙

### 10.1 테스트 항목

- [ ] 자연어 질의 - 지원되는 질의 유형 파싱
- [ ] Tool 선택 - 질의에 적합한 Tool 호출
- [ ] 차트 스펙 생성 - 올바른 형식의 ChartSpec 반환
- [ ] Rate Limiting - 분당 10회 초과 시 429 반환
- [ ] 타임아웃 - 5초 초과 시 408 반환
- [ ] 에러 핸들링 - 지원하지 않는 질의에 대한 안내 메시지

### 10.2 테스트 도구

| 도구            | 용도               |
|---------------|------------------|
| JUnit 5       | 단위 테스트           |
| WebTestClient | 통합 테스트           |
| StepVerifier  | Reactive 스트림 테스트 |
| WireMock      | Claude API 모킹    |

## 11. 개발 시 주의사항

1. **WebFlux 기반**: 블로킹 코드 사용 금지
2. **Claude API 비용**: 불필요한 호출 최소화
3. **프롬프트 관리**: 시스템 프롬프트 버전 관리
4. **에러 메시지**: 사용자 친화적인 메시지 반환
5. **캐싱**: 동일 질의에 대한 결과 캐싱 고려

## 12. 환경 변수

| 변수명                    | 설명                          |
|------------------------|-----------------------------|
| `CLAUDE_API_KEY`       | Claude API 키                |
| `CLAUDE_MODEL`         | 사용 모델 (claude-3-5-sonnet 등) |
| `RESTAURANT_GRPC_HOST` | restaurant-service gRPC 호스트 |
| `RESTAURANT_GRPC_PORT` | restaurant-service gRPC 포트  |
| `REVIEW_GRPC_HOST`     | review-service gRPC 호스트     |
| `REVIEW_GRPC_PORT`     | review-service gRPC 포트      |

## 13. 참조 문서

| 문서       | 경로                                    |
|----------|---------------------------------------|
| API 설계   | `docs/prd/05-api.md` - 5.6            |
| 시스템 아키텍처 | `docs/prd/03-architecture.md` - 3.3.6 |
| gRPC 통신  | `docs/prd/03-architecture.md` - 3.2   |
