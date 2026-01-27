# crawling-service CLAUDE.md

## Quick Reference

| 항목 | 값 |
|------|-----|
| 포트 | 8086 |
| 아키텍처 | Spring MVC (동기식) |
| DB | MongoDB, Redis |
| 역할 | 크롤링, 중복 감지, 데이터 병합 |

> **Note**: Playwright의 동기적 API와 배치 작업 특성상 Spring MVC 사용

---

## 기술 스택

| 기술 | 용도 |
|------|------|
| Spring Boot 4.0.2 | 프레임워크 |
| Playwright (Java) | 웹 크롤링 |
| java-string-similarity | 유사도 계산 |
| Uber H3 | 지리공간 인덱싱 |
| Spring Batch | 배치 스케줄링 |

---

## 크롤링 대상

| 플랫폼 | 컬렉션 | 우선순위 |
|--------|--------|----------|
| 블루리본 | blueRibbon | 높음 |
| 식신 | sikSin | 높음 |
| 미슐랭 가이드 | michelin | 높음 |

---

## 데이터 처리 파이프라인

```
1️⃣ Playwright 크롤링 → temp 컬렉션
    ↓
2️⃣ CP 동기화 (temp → 본 컬렉션)
    ↓
3️⃣ Restaurant 변환 (표준 형식 + H3 인덱스)
    ↓
4️⃣ 중복 감지 (3단계)
    ↓
5️⃣ 데이터 병합 (Null-fill)
    ↓
6️⃣ Redis Geo 갱신
```

---

## 중복 감지 알고리즘

```
Step 1: Redis Geo 반경 100m 검색
    → 없음: 신규 INSERT
    ↓
Step 2: 이름 유사도 (JaroWinkler ≥ 0.75)
    → 미달: 신규 INSERT
    ↓
Step 3: 주소 정규화 + 유사도 (Levenshtein ≥ 0.90)
    → 미달: 신규 INSERT
    → 모두 만족: UPDATE (병합)
```

---

## 주소 정규화

도로명 + 건물번호까지만 추출:
```
"서울 강남구 도산대로72길 16 지하1층"
    → "서울 강남구 도산대로72길 16"
```

---

## 데이터 병합 (Null-fill)

| 필드 | 전략 |
|------|------|
| cpId, score, menu, site | CP별 개별 저장 |
| name, address | 먼저 값이 있는 CP 사용 |
| phone, parkingYn | null이면 다른 CP로 채움 |
| foodTypes | 모든 CP 합집합 |

---

## 배치 스케줄링

| 작업 | 주기 |
|------|------|
| 크롤링 | 주 1회 |
| 데이터 동기화 | 크롤링 후 자동 |
| Redis Geo 갱신 | 동기화 후 자동 |

---

## 주의사항

1. **Spring MVC**: WebFlux가 아닌 동기식
2. **Playwright**: 브라우저 인스턴스 종료 필수
3. **크롤링 윤리**: robots.txt 준수, 딜레이 적용
4. **대용량**: Bulk Write 1000개 단위

---

## 참조 문서

| 문서 | 경로 |
|------|------|
| 아키텍처 | `docs/prd/03-architecture.md` - 3.3.7 |
| 데이터 모델 | `docs/prd/04-data-model.md` - 4.2 |
