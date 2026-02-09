# 작업 일지 - 2026-02-09

## 작업 목표
- viewport 캐시를 H3 SET 인덱스 + Restaurant Hash 기반 hot load 방식으로 전환
- 기존 JSON blob read-through 캐시 제거
- 전체 교체(RENAME) 패턴으로 sync 시 정합성 보장

## 작업 내역

### [x] Phase 1: crawling-service — H3 인덱스 + Detail Hash 적재
- [x] crawling-service H3/Detail 캐시 적재 구현

### [x] Phase 2: restaurant-service — viewport API 전환
- [x] restaurant-service viewport 캐시 전환

### [ ] Phase 3: 통합 검증
- [ ] E2E 테스트 (sync → viewport API 조회)
- [ ] Valkey CLI 키 구조 확인

## 멀티 세션 병렬 구현 가이드

### 세션 구성
| 세션 | 담당 | 의존성 |
|------|------|--------|
| 세션 A | Phase 1 (crawling-service) | 없음 — 독립 작업 |
| 세션 B | Phase 2 (restaurant-service) | 없음 — 독립 작업 (Valkey 키 규칙만 합의) |
| 세션 A or B | Phase 3 (통합 검증) | Phase 1, 2 모두 완료 후 |

### 공유 인터페이스 (세션 간 합의 사항)
Phase 1과 Phase 2는 Valkey 키 네이밍 규칙만 공유하며 코드 의존성 없음:
- `restaurant:detail:{id}` — Hash (필드: id, name, address, lat, lng, foodTypes, mainCategory, blueRibbonId, sikSinId, michelinId, ribbonCount, sikSinCount, userScore, michelinType, isGreenStar, avgRating, reviewCount)
- `restaurant:h3:{resolution}:{h3Index}` — SET of restaurant IDs

### 주의사항
- 공유 파일 없음 (서로 다른 서비스 디렉토리)
- Valkey는 같은 인스턴스이나 키 네임스페이스가 분리되어 충돌 없음
- Phase 3 통합 검증은 반드시 Phase 1, 2 완료 후 진행

## 메모
- 프론트엔드 변경 없음 (API 응답 형식 동일)
- restaurant:marker:{id} → restaurant:detail:{id}로 통합 대체
