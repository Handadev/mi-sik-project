# admin-statistics-agent-service CLAUDE.md

## Quick Reference

| 항목 | 값 |
|------|-----|
| 포트 | 8085 |
| 아키텍처 | Spring WebFlux (Reactive) |
| 역할 | AI 통계 분석 - Claude API Tool Use 기반 자연어 통계 질의 |

---

## 기술 스택

| 기술 | 용도 |
|------|------|
| Spring Boot 4.0.2 | 프레임워크 |
| Claude API | AI 자연어 처리 (Tool Use) |
| gRPC | 다른 서비스 데이터 조회 |

---

## 주요 API

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v1/ai-stats/query | 자연어 통계 질의 |
| GET | /api/v1/ai-stats/suggestions | 추천 질문 목록 |
| GET | /api/v1/statistics/overview | 전체 통계 개요 |

---

## Claude Tool Use

### 사전 정의 Tool

| Tool | 설명 | 예시 질의 |
|------|------|----------|
| getRestaurantRanking | 음식점 순위 | "리뷰 많은 음식점 10개" |
| getReviewStats | 리뷰 통계 | "카테고리별 평균 평점" |
| getTimeSeriesData | 시계열 추이 | "최근 6개월 신규 가입자" |
| getCategoryDistribution | 분포 | "카테고리별 음식점 분포" |
| getSearchKeywordTrends | 검색어 트렌드 | "인기 검색어 Top 10" |
| getUserActivityStats | 활동 통계 | "요일별 리뷰 작성 패턴" |

---

## ChartSpec 응답

```java
{
  chartType: "bar" | "line" | "pie" | "doughnut" | "radar",
  title: String,
  data: {
    labels: [String],
    datasets: [{ label, data, backgroundColor }]
  },
  options: { ... }
}
```

---

## 보안

| 항목 | 정책 |
|------|------|
| SQL Injection 방지 | Tool 기반 접근 (직접 SQL 실행 X) |
| Rate Limiting | 관리자당 10회/분 |
| 쿼리 타임아웃 | 5초 초과 시 취소 |
| 감사 로그 | 모든 AI 질의 기록 |

---

## 응답 시간

| 단계 | 예상 시간 |
|------|----------|
| Claude API | 1-2초 |
| 데이터 조회 | 0.5-1초 |
| 총합 | **2-4초** |

→ 프론트엔드에서 로딩 스피너 표시

---

## 주의사항

1. **WebFlux**: `block()` 호출 금지
2. **Claude API 비용**: 불필요한 호출 최소화
3. **프롬프트 관리**: 시스템 프롬프트 버전 관리
4. **에러 메시지**: 사용자 친화적 안내

---

## 참조 문서

| 문서 | 경로 |
|------|------|
| API 설계 | `docs/prd/05-api.md` - 5.6 |
| 아키텍처 | `docs/prd/03-architecture.md` - 3.3.6 |
