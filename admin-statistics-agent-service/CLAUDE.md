# admin-statistics-agent-service

## 빌드 및 실행

```bash
./gradlew bootRun                    # 개발 실행
./gradlew test                       # 테스트
./gradlew build                      # 빌드
```

| 항목 | 값 |
|------|-----|
| 포트 | 8085 |
| 아키텍처 | Spring WebFlux (Reactive) |
| DB | MariaDB (QueryHistory 저장) |

## 주요 의존성

| 의존성 | 용도 |
|--------|------|
| Spring Boot 4.0.2 | 프레임워크 |
| Spring WebFlux | Reactive HTTP |
| Claude API (Anthropic) | AI Tool Use 자연어 처리 |
| gRPC Reactor stubs | 다른 서비스 데이터 조회 |

## 패키지 구조

```
org.mesik.adminstatisticsagent/
├── controller/     AiStatsController
├── service/        AiAgentService(Impl), ClaudeService(Impl),
│                   ChartSpecConverter, ToolExecutor,
│                   QueryHistoryService, SuggestionService, PromptTemplate
├── tool/           StatisticsTool(인터페이스), ToolRegistry,
│                   RestaurantRankingTool, ReviewStatsTool,
│                   TimeSeriesDataTool, CategoryDistributionTool
│                   (세부 사항: tool/CLAUDE.md 참조)
├── grpc/           RestaurantGrpcClient, ReviewGrpcClient, UserGrpcClient
├── dto/            AiStatsRequest, AiStatsResponse, ChartType
│                   tool/ (각 Tool 결과 DTO)
├── entity/         QueryHistory
├── repository/     QueryHistoryRepository
└── exception/      ErrorCode, BusinessException, GlobalExceptionHandler
```

세부 사항: `tool/CLAUDE.md` 참조

## 환경 변수

| 변수 | 설명 |
|------|------|
| `CLAUDE_API_KEY` | Anthropic API 키 |
| `CLAUDE_MODEL` | 사용 모델 (claude-opus-4-5 등) |
| `SPRING_R2DBC_URL` | MariaDB R2DBC URL |

## 코딩 규칙

### AI 처리 흐름

```
POST /api/v1/ai-stats/query {query: "리뷰 많은 음식점 10개"}
    → ClaudeService: Claude API 호출 (Tool Use 모드)
    → ToolExecutor: tool_use 응답 → 해당 Tool.execute()
    → gRPC로 데이터 조회 (RestaurantGrpcClient 등)
    → ChartSpecConverter: 결과 → ChartSpec (Chart.js 호환)
    → AiStatsResponse 반환
```

### ChartSpec 응답 형식

```java
{
  chartType: "bar" | "line" | "doughnut" | "radar",
  title: String,
  data: { labels: [String], datasets: [{ label, data, backgroundColor }] },
  options: { ... }
}
```

### 주의사항

1. **WebFlux**: `block()` 호출 금지
2. **Claude API 비용**: Tool 호출 최소화, 캐싱 활용
3. **응답 시간**: Claude API 1-2초 + 데이터 조회 0.5-1초 (프론트엔드 로딩 스피너 필수)
4. **Rate Limiting**: 관리자당 10회/분 (Gateway에서 적용)
5. **감사 로그**: 모든 AI 질의를 `QueryHistory`에 저장

## 참조 문서

| 문서 | 경로 |
|------|------|
| API 설계 | `docs/prd/05-api.md` - 5.6 |
| 아키텍처 | `docs/prd/03-architecture.md` - 3.3.6 |
