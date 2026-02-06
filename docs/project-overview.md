# claude-mat-zip 프로젝트 구조 및 AI 통계 시스템

---

## 1. 전체 시스템 아키텍처

마이크로서비스 기반의 맛집 추천/리뷰 플랫폼으로, 사용자 프론트엔드와 관리자 대시보드를 분리하여 운영합니다.

```mermaid
graph TB
    subgraph Clients ["클라이언트"]
        USER["👤 사용자<br/>(me-sik-front)"]
        ADMIN["🔧 관리자<br/>(admin-front)"]
    end

    subgraph Gateway ["API Gateway :8080"]
        GW["Spring Cloud Gateway<br/>JWT 인증 · CORS · Rate Limiting"]
    end

    subgraph Backend ["백엔드 서비스"]
        US["user-service<br/>:8081 / gRPC :9091<br/>회원가입 · 로그인 · 프로필"]
        RS["restaurant-service<br/>:8082 / gRPC :9092<br/>음식점 CRUD · 위치 검색"]
        RV["review-service<br/>:8083 / gRPC :9093<br/>리뷰 · 평점 · 신고"]
        AS["admin-service<br/>:8084<br/>관리자 인증 · 콘텐츠 관리"]
        AI["admin-statistics-agent<br/>:8085<br/>🤖 AI 자연어 통계 분석"]
        CR["crawling-service<br/>:8086<br/>웹 크롤링 · 데이터 수집"]
    end

    subgraph Storage ["데이터 저장소"]
        MARIA[("MariaDB<br/>사용자 · 리뷰 · 관리자")]
        MONGO[("MongoDB<br/>음식점 · 크롤링 데이터")]
        VALKEY[("Valkey (Redis)<br/>캐시 · 세션 · Rate Limit")]
    end

    subgraph External ["외부 서비스"]
        CLAUDE["Claude API<br/>(Anthropic)"]
        NAVER["Naver Maps API"]
        CRAWL_SRC["크롤링 소스<br/>블루리본 · 식신 · 미슐랭"]
    end

    USER -->|Next.js 16+ :3000| GW
    ADMIN -->|Next.js 16+ :3001| GW

    GW --> US
    GW --> RS
    GW --> RV
    GW --> AS
    GW --> AI
    GW --> CR

    US --- MARIA
    US --- VALKEY
    RV --- MARIA
    RV --- VALKEY
    RS --- MONGO
    RS --- VALKEY
    AS --- MARIA
    AI --- MARIA
    AI --- VALKEY
    CR --- MONGO
    CR --- VALKEY

    AI -.->|Tool Use| CLAUDE
    USER -.-> NAVER
    CR -.->|Playwright| CRAWL_SRC

    AI -->|gRPC| US
    AI -->|gRPC| RS
    AI -->|gRPC| RV
```

### 기술 스택 요약

| 계층 | 기술 |
|------|------|
| **프론트엔드** | Next.js 16+, TypeScript, Tailwind CSS, shadcn/ui, Recharts |
| **API Gateway** | Spring Cloud Gateway (WebFlux), JWT 인증 |
| **백엔드** | Spring Boot 4.0.2, WebFlux (Reactive), gRPC |
| **AI** | Anthropic Claude API (Tool Use / Function Calling) |
| **데이터베이스** | MariaDB (R2DBC), MongoDB, Valkey |
| **크롤링** | Playwright, H3 Geospatial Index |
| **인프라** | Docker Compose, GitHub Actions |

### 서비스 간 통신

- **클라이언트 → Gateway**: REST API (HTTPS)
- **Gateway → 백엔드**: HTTP 라우팅 + JWT 전달
- **AI Agent → 백엔드**: gRPC (Protocol Buffers)로 데이터 조회
- **AI Agent → Claude**: Anthropic SDK (Tool Use 프로토콜)

---

## 2. AI 자연어 명령 기반 차트 생성 시스템

관리자가 한국어 자연어로 질문하면 AI가 적절한 도구를 선택하여 데이터를 조회하고, 차트로 시각화합니다.

```mermaid
sequenceDiagram
    actor Admin as 관리자
    participant FE as Admin Frontend<br/>(Next.js)
    participant GW as Gateway<br/>(:8080)
    participant Agent as Statistics Agent<br/>(:8085)
    participant Claude as Claude API<br/>(Anthropic)
    participant Tools as Tool Executor
    participant gRPC as Backend Services<br/>(gRPC)
    participant DB as Database

    Admin->>FE: "리뷰가 많은 음식점 TOP 10"
    FE->>GW: POST /api/v1/ai-stats/query
    GW->>GW: JWT 검증 + Rate Limit 체크
    GW->>Agent: 요청 전달

    rect rgb(235, 245, 255)
        Note over Agent,Claude: Agentic Loop (Tool Use)
        Agent->>Claude: 사용자 질문 + 6개 Tool 정의 전송
        Claude->>Claude: 질문 분석 → 도구 선택
        Claude-->>Agent: tool_use: getRestaurantRanking<br/>{limit: 10, criteria: "reviewCount"}
    end

    rect rgb(255, 245, 235)
        Note over Agent,DB: Tool 실행 (데이터 조회)
        Agent->>Tools: 도구 실행 요청
        Tools->>gRPC: restaurant-service (gRPC :9092)
        gRPC->>DB: MongoDB 조회
        DB-->>gRPC: 음식점 데이터
        Tools->>gRPC: review-service (gRPC :9093)
        gRPC->>DB: MariaDB 조회
        DB-->>gRPC: 리뷰 통계
        gRPC-->>Tools: 집계 결과
        Tools-->>Agent: RestaurantRankingResult
    end

    rect rgb(235, 245, 255)
        Note over Agent,Claude: 최종 분석
        Agent->>Claude: Tool 실행 결과 전달
        Claude->>Claude: 데이터 분석 + 인사이트 생성
        Claude-->>Agent: 분석 텍스트 응답 (END_TURN)
    end

    rect rgb(235, 255, 235)
        Note over Agent,Agent: ChartSpec 변환
        Agent->>Agent: ChartSpecConverter<br/>→ chartType: "bar"<br/>→ labels, datasets, colors
    end

    Agent-->>GW: AiStatsResponse
    GW-->>FE: JSON 응답

    rect rgb(255, 245, 255)
        Note over FE,FE: 프론트엔드 렌더링
        FE->>FE: DynamicChart → BarChartRenderer
        FE->>FE: Recharts로 인터랙티브 차트 생성
    end

    FE-->>Admin: 차트 + AI 분석 결과 표시
```

### AI Agent가 사용하는 6가지 도구

```mermaid
graph LR
    QUERY["🗣️ 관리자 자연어 질문"] --> CLAUDE["🤖 Claude API"]

    CLAUDE --> T1["📊 getRestaurantRanking<br/>음식점 순위"]
    CLAUDE --> T2["📝 getReviewStats<br/>리뷰 통계"]
    CLAUDE --> T3["📈 getTimeSeriesData<br/>시계열 추이"]
    CLAUDE --> T4["🥧 getCategoryDistribution<br/>카테고리 분포"]
    CLAUDE --> T5["🔍 getSearchKeywordTrends<br/>검색 키워드 트렌드"]
    CLAUDE --> T6["👥 getUserActivityStats<br/>사용자 활동 패턴"]

    T1 -->|Bar Chart| CHART["📉 ChartSpec"]
    T2 -->|Bar Chart| CHART
    T3 -->|Line Chart| CHART
    T4 -->|Doughnut Chart| CHART
    T5 -->|Bar Chart| CHART
    T6 -->|Radar / Line| CHART
```

### 질문 예시와 생성되는 차트

| 자연어 질문 | 선택되는 도구 | 차트 타입 |
|------------|--------------|----------|
| "리뷰가 많은 음식점 10개 보여줘" | getRestaurantRanking | 가로 막대 차트 |
| "최근 6개월 신규 가입자 추이" | getTimeSeriesData | 꺾은선 차트 |
| "카테고리별 음식점 분포" | getCategoryDistribution | 도넛 차트 |
| "요일별 리뷰 작성 패턴 분석해줘" | getUserActivityStats | 레이더 차트 |
| "이번주 인기 검색어 TOP 20" | getSearchKeywordTrends | 가로 막대 차트 |
| "카테고리별 평균 평점 비교" | getReviewStats | 세로 막대 차트 |

### 핵심 설계 포인트

- **Tool Use 패턴**: Claude가 자율적으로 적절한 도구를 선택 (관리자가 차트 타입을 지정할 필요 없음)
- **Agentic Loop**: 복잡한 질문은 여러 도구를 순차 호출하여 종합 분석 가능
- **ChartSpec 추상화**: 백엔드에서 차트 사양을 정의하고, 프론트엔드는 렌더링만 담당
- **Reactive 파이프라인**: Spring WebFlux + gRPC로 비동기 처리 (2~4초 응답)
- **보안**: 관리자 전용 접근, Rate Limiting (10회/분), 모든 쿼리 이력 감사 로그 기록
