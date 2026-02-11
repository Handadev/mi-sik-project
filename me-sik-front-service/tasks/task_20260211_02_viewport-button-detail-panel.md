# me-sik-front-service 작업 일지 - 2026-02-11

## 작업 내역

### [x] Phase 1: Viewport 버튼 클릭 전환
- [x] 1. page.tsx 수정: activeViewportParams 상태 도입, useViewportRestaurants 연동
- [x] 2. page.tsx 수정: 초기 로드 시 mapBounds 기반 자동 설정 (useEffect + ref)
- [x] 3. page.tsx 수정: handleSearchHere에서 activeViewportParams 설정 (이후 버튼 클릭 갱신)
- [x] 4. 마커(useMapMarkers)는 autoFetch 유지 (디바운스로 자동 갱신)

### [x] Phase 2: 상세 패널 MongoDB 조회
- [x] 1. RestaurantDetailPanel 테스트 작성 (useRestaurantDetail 연동, 스켈레톤 표시)
- [x] 2. RestaurantDetailPanel.tsx 수정: useRestaurantDetail 훅 통합
- [x] 3. RestaurantDetailPanel.tsx 수정: 로딩 스켈레톤 추가 (phone, operatingHour, menu)
- [x] 4. page.tsx 수정: handleMarkerClick fallback 처리 (목록에 없는 마커 클릭 시)
- [x] 5. 테스트 통과 및 빌드 확인

### [x] 버그 수정 (3개 이슈)
- [x] 이슈1: 버튼 클릭 시 지도 초기 좌표로 복귀 → autoFetch:false 제거로 해결
- [x] 이슈2: 초기 로드 시 데이터 없음 → 초기 mapBounds로 자동 설정 useEffect 추가
- [x] 이슈3: 마커 미표시 → autoFetch 복원으로 debouncedBounds 정상 갱신

## 메모
- 마커: autoFetch(디바운스)로 지도 이동 시 자동 갱신
- 목록: 초기 1회 자동 로드 + 이후 "여기 음식점 보기" 버튼 클릭으로만 갱신
- shouldRefreshMarkers 초기값: false (데이터 자동 로드되므로 버튼 불필요)
