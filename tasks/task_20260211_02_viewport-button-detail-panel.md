# 작업 일지 - 2026-02-11

## 작업 목표
- viewport 이동 시 자동 API 호출 → "여기 음식점 보기" 버튼 클릭 시에만 호출으로 전환
- 마커/목록 클릭 시 상세 패널에 MongoDB 전체 데이터 조회 표시

## 작업 내역

### [x] Phase 1: Viewport 버튼 클릭 전환
- [x] me-sik-front-service: autoFetch 비활성화 + activeViewportParams 도입 + mapStore 초기값 변경

### [x] Phase 2: 상세 패널 MongoDB 조회
- [x] me-sik-front-service: RestaurantDetailPanel에 useRestaurantDetail 통합 + 마커 클릭 fallback

## 메모
- useMapMarkers 훅은 이미 autoFetch: false 지원 → 훅 수정 불필요
- useRestaurantDetail 훅도 이미 존재 → 패널 컴포넌트에서 활용
- 백엔드 변경 없음 (GET /api/v1/restaurants/{id} 이미 활성화)
