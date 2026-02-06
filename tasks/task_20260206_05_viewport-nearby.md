# 작업 일지 - 2026-02-06

## 작업 목표
- 원형 반경(nearby) 기반 음식점 조회를 사각 뷰포트(viewport) 기반으로 전환
- H3 + Redis 캐싱으로 성능 최적화
- 기존 /nearby API 제거, /viewport로 교체

## 작업 내역

### [x] Phase 1: 백엔드 - 뷰포트 기반 조회 API (restaurant-service)
- [x] restaurant-service 뷰포트 API 구현

### [x] Phase 2: 프론트엔드 - 뷰포트 기반 전환 (me-sik-front-service)
- [x] me-sik-front-service 뷰포트 조회 전환

### [ ] Phase 3: 통합 검증
- [ ] E2E 테스트 (docker-compose 환경)
- [ ] Redis 캐시 히트 확인

## 메모
- 병렬 세션: Phase 1(백엔드), Phase 2(프론트엔드) 동시 진행
- Phase 3은 Phase 1, 2 모두 완료 후 진행
- API 스펙: GET /api/v1/restaurants/viewport?swLat&swLng&neLat&neLng&zoom&mainCategory&minRating&sort&page&size
- 응답: 기존 RestaurantListResponse 동일
