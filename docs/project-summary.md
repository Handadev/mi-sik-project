# Claude Mat-Zip (클로드 맛집) - 프로젝트 소개

---

## 1. 프로젝트 생성 배경

기존 맛집 정보는 여러 플랫폼(블루리본, 식신, 미슐랭 등)에 분산되어 있어
사용자가 통합적으로 비교하기 어렵고, 신뢰할 수 있는 리뷰 데이터를 한곳에서 확인하기 힘든 상황이었습니다.

또한 관리자 입장에서는 플랫폼 운영 데이터를 분석하려면 직접 쿼리를 작성해야 하는 번거로움이 있었고,
비개발자 관리자는 데이터 기반 의사결정이 사실상 불가능했습니다.

이러한 문제를 해결하기 위해, **다양한 맛집 데이터를 자동 수집/통합**하고
**AI를 활용해 자연어로 통계를 질의**할 수 있는 통합 플랫폼을 기획했습니다.

---

## 2. 프로젝트 목적

| 목적 | 설명 |
|------|------|
| **맛집 데이터 통합** | 블루리본, 식신, 미슐랭 등 여러 소스의 맛집 데이터를 자동 크롤링하여 하나의 플랫폼에 통합 |
| **위치 기반 탐색** | 사용자 현재 위치를 기반으로 주변 맛집을 지도에서 시각적으로 탐색 |
| **리뷰 커뮤니티** | 사용자가 직접 방문 후기와 평점을 남기는 리뷰 시스템 운영 |
| **AI 통계 분석** | 관리자가 자연어("리뷰 많은 음식점 10개 보여줘")로 질의하면 AI가 데이터를 조회하고 차트와 함께 인사이트 제공 |

---

## 3. 사용된 기술

### 3-1. 프론트엔드

| 기술 | 용도 |
|------|------|
| Next.js 16+ | React 기반 풀스택 프레임워크 (SSR/SSG) |
| TypeScript | 타입 안전성 확보 |
| Tailwind CSS + shadcn/ui | 스타일링 및 UI 컴포넌트 |
| Naver Maps API | 사용자 서비스 지도 렌더링 |
| Chart.js | 관리자 서비스 동적 차트 |

### 3-2. 백엔드

| 기술 | 용도 |
|------|------|
| Java 21 | 메인 언어 |
| Spring Boot 4.0.2 | 애플리케이션 프레임워크 |
| Spring WebFlux | 비동기/논블로킹 Reactive 처리 |
| Spring Cloud Gateway | API 게이트웨이 (인증, 라우팅, Rate Limiting) |
| gRPC + Protocol Buffers | 마이크로서비스 간 고성능 통신 |
| Playwright (Java) | 웹 크롤링 (맛집 데이터 수집) |

### 3-3. 데이터베이스

| DB | 용도 | 저장 데이터 |
|----|------|------------|
| MariaDB | RDBMS | 사용자, 리뷰, 인증 정보 |
| MongoDB | Document DB | 음식점 상세 정보, 메뉴, 크롤링 데이터 |
| Valkey (Redis 호환) | In-Memory | 세션, 캐시, 실시간 검색어 |

### 3-4. 인프라

| 기술 | 용도 |
|------|------|
| Docker & Docker Compose | 전체 서비스 컨테이너화 |
| GitHub Actions | CI/CD 파이프라인 |

### 3-5. 아키텍처 개요

```mermaid
graph TB
    subgraph Client["Client Layer"]
        FE["🍽️ me-sik-front-service<br/>(사용자 웹 · Next.js)"]
        ADMIN_FE["📊 admin-front-service<br/>(관리자 웹 · Next.js)"]
    end

    subgraph Gateway["Gateway Layer"]
        GW["🚪 gateway-service<br/>(인증 · 라우팅 · Rate Limiting)"]
    end

    subgraph Backend["Service Layer"]
        USER["👤 user-service<br/>(회원가입 · 로그인 · 프로필)"]
        REST["🏪 restaurant-service<br/>(맛집 CRUD · 검색 · 위치기반)"]
        REVIEW["⭐ review-service<br/>(리뷰 CRUD · 평점 집계)"]
        ADMIN_SVC["🔧 admin-service<br/>(사용자관리 · 콘텐츠관리 · 신고처리)"]
        STATS["🤖 stats-agent-service<br/>(AI 자연어 통계 분석)"]
        CRAWL["🕷️ crawling-service<br/>(Playwright 크롤링 · 데이터 정제 · 중복 감지)"]
    end

    subgraph AI["AI Layer"]
        CLAUDE["☁️ Claude API<br/>(Tool Use)"]
    end

    subgraph Data["Data Layer"]
        MARIA[("🐬 MariaDB<br/>Users · Reviews")]
        MONGO[("🍃 MongoDB<br/>Restaurants · Menus")]
        VALKEY[("⚡ Valkey<br/>Session · Cache")]
    end

    subgraph External["External Sources"]
        BR["블루리본"]
        SS["식신"]
        MC["미슐랭"]
    end

    FE -->|HTTP| GW
    ADMIN_FE -->|HTTP| GW

    GW -->|HTTP| USER
    GW -->|HTTP| REST
    GW -->|HTTP| REVIEW
    GW -->|HTTP| ADMIN_SVC
    GW -->|HTTP| STATS

    STATS <-->|gRPC| USER
    STATS <-->|gRPC| REST
    STATS <-->|gRPC| REVIEW
    STATS -->|API| CLAUDE

    ADMIN_SVC <-->|gRPC| USER
    ADMIN_SVC <-->|gRPC| REST
    ADMIN_SVC <-->|gRPC| REVIEW

    USER --> MARIA
    USER --> VALKEY
    REVIEW --> MARIA
    REST --> MONGO
    CRAWL --> MONGO
    CRAWL --> VALKEY

    BR -->|크롤링| CRAWL
    SS -->|크롤링| CRAWL
    MC -->|크롤링| CRAWL

    classDef client fill:#e0f2fe,stroke:#0284c7,color:#0c4a6e
    classDef gateway fill:#fef3c7,stroke:#d97706,color:#78350f
    classDef backend fill:#f0fdf4,stroke:#16a34a,color:#14532d
    classDef ai fill:#fae8ff,stroke:#a855f7,color:#581c87
    classDef data fill:#fff1f2,stroke:#e11d48,color:#881337
    classDef external fill:#f1f5f9,stroke:#64748b,color:#334155

    class FE,ADMIN_FE client
    class GW gateway
    class USER,REST,REVIEW,ADMIN_SVC,STATS,CRAWL backend
    class CLAUDE ai
    class MARIA,MONGO,VALKEY data
    class BR,SS,MC external
```

- 총 9개 서비스로 구성된 마이크로서비스 아키텍처
- 서비스 간 통신은 gRPC (HTTP/2 기반, REST 대비 고성능)
- 클라이언트-서버 통신은 Gateway를 통한 REST API
- 외부 맛집 플랫폼(블루리본, 식신, 미슐랭)에서 Playwright로 데이터 자동 수집

---

## 4. 사용된 AI

### 4-1. Claude API (Anthropic) - 서비스 내 AI 기능

관리자 대시보드에 **자연어 통계 질의 시스템**을 구현했습니다.

**동작 방식: Claude Tool Use (Function Calling)**

```
관리자: "카테고리별 음식점 분포 보여줘"
        ↓
  Claude API가 질의를 분석하고
  적절한 Tool(getCategoryDistribution)을 선택
        ↓
  Stats-Agent가 Tool 실행 → gRPC로 실제 DB 데이터 조회
        ↓
  조회 결과를 Claude에게 전달
        ↓
  Claude가 데이터를 해석하여 자연어 인사이트 생성
  + ChartSpec(차트 데이터)으로 변환하여 프론트에 전달
        ↓
  관리자 화면에 차트 + 설명 텍스트 표시
```

**사전 정의된 4개 Tool:**

| Tool | 기능 | 예시 질의 |
|------|------|----------|
| getRestaurantRanking | 음식점 순위 조회 | "리뷰 많은 음식점 10개" |
| getReviewStats | 리뷰 통계 | "카테고리별 평균 평점" |
| getTimeSeriesData | 시계열 추이 | "최근 6개월 신규 가입자" |
| getCategoryDistribution | 분포 데이터 | "음식 카테고리별 분포" |

**핵심 포인트:**
- AI가 직접 DB에 접근하지 않고, 사전 정의된 Tool을 통해서만 데이터 조회 (보안)
- SQL Injection 등 악의적 질의 원천 차단
- 조회 결과를 Chart.js 호환 차트로 자동 변환하여 시각화 제공

### 4-2. Claude Code (Anthropic) - 개발 도구

프로젝트의 설계, 코딩, 테스트, 리팩토링 전 과정에서
**Claude Code (CLI 기반 AI 코딩 에이전트)**를 활용했습니다.

| 활용 영역 | 내용 |
|----------|------|
| PRD 작성 | 프로젝트 요구사항 문서(PRD) 전체를 AI와 협업하여 작성 |
| 아키텍처 설계 | 마이크로서비스 구조, gRPC 통신 설계 |
| 코드 구현 | 백엔드/프론트엔드 전체 코드를 AI와 페어 프로그래밍 |
| TDD | 테스트 먼저 작성 후 구현하는 방식으로 AI가 테스트/구현 코드 모두 생성 |
| 코드 리뷰 | AI가 작성한 코드를 검토하고 개선점 제안 |
| Task 관리 | 작업 단위를 Phase별로 분리하고 진행 상황을 추적 |

---

## 요약

> **클로드 맛집**은 여러 맛집 플랫폼의 데이터를 자동 수집하여 통합하고,
> 사용자에게는 지도 기반 맛집 탐색과 리뷰 기능을,
> 관리자에게는 AI 자연어 통계 분석 기능을 제공하는
> **마이크로서비스 기반 풀스택 플랫폼**입니다.
>
> 서비스 내 AI 기능(Claude API Tool Use)과
> 개발 과정 전체(Claude Code)에서 AI를 적극 활용한 프로젝트입니다.
