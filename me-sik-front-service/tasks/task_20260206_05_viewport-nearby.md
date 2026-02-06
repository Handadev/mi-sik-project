# me-sik-front-service 작업 일지 - 2026-02-06

## 작업 내역

### [x] Phase 1: 뷰포트 기반 조회 전환

- [x] 1. ViewportSearchParams 타입 추가
- [x] 2. getViewportRestaurants() API 함수 구현
- [x] 3. mapStore에 mapBounds 상태 추가
- [x] 4. useViewportRestaurants 훅 구현
- [x] 5. useMapMarkers.ts 수정 (뷰포트 기반 전환)
- [x] 6. page.tsx 수정 (뷰포트 기반 전환)

### [x] Phase 2: 기존 nearby 코드 제거

- [x] 7. getNearbyRestaurants() API 함수 제거
- [x] 8. useNearbyRestaurants 훅 제거
- [x] 9. useMapMarkers에서 nearby 관련 코드 제거
- [x] 10. 기존 nearby 관련 테스트 제거/수정

## 참조 파일
- useMapMarkers.ts (lib/hooks/map/useMapMarkers.ts) - 핵심 수정 대상
- page.tsx (app/(main)/page.tsx) - handleBoundsChanged, handleSearchHere 수정
- mapStore.ts (lib/stores/mapStore.ts) - bounds 상태 추가
- restaurant.ts API (lib/api/restaurant.ts) - viewport 함수 추가

## 메모
- API 스펙: GET /api/v1/restaurants/viewport?swLat&swLng&neLat&neLng&zoom&mainCategory&minRating&sort&page&size
- 응답: 기존 RestaurantListResponse 동일
