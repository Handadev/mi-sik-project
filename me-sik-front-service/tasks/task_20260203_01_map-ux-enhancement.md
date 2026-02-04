# me-sik-front-service 작업 일지 - 2026-02-03

## 작업 목표
- 지도 기반 맛집 탐색 UX 대폭 개선
- 기존 미연동 컴포넌트 연결 및 신규 기능 구현

## 필수 참조 스킬
> **중요**: 모든 작업 시 아래 스킬을 반드시 참고하여 구현할 것
> - `/vercel-react-best-practices` - React/Next.js 성능 최적화 가이드
> - `/web-design-guidelines` - Web Interface Guidelines 준수

---

## 병렬 작업 구조

```
[Phase 0] 공통 기반 (선행 필수) ──┬──────────┬──────────┐
                                 ▼          ▼          ▼
                            [세션 A]    [세션 B]    [세션 C]
                                 │          │          │
                                 └──────────┼──────────┘
                                            ▼
                                    [Phase 통합]
```

---

## [x] Phase 0: 공통 기반 (선행 필수)
> **단일 세션에서 먼저 완료** - 모든 세션이 사용할 기반 구축

### [x] 0-1. mapStore 확장
- [x] 테스트: 신규 상태/액션 단위 테스트
- [x] 구현: isDetailPanelOpen 상태 추가
- [x] 구현: hoveredRestaurantId 상태 추가
- [x] 구현: shouldRefreshMarkers 상태 추가
- [x] 구현: lastSearchCenter 상태 추가
- [x] 구현: openDetailPanel(restaurant) 액션
- [x] 구현: closeDetailPanel() 액션
- [x] 구현: setHoveredRestaurantId 액션
- [x] 구현: setShouldRefreshMarkers 액션
- [x] 구현: setLastSearchCenter 액션
- [x] 파일: `src/lib/stores/mapStore.ts`

### [x] 0-2. haversine 거리 계산 유틸
- [x] 테스트: 거리 계산 정확도 테스트
- [x] 구현: haversineDistance(coord1, coord2) 함수
- [x] 구현: isDistanceExceeded(coord1, coord2, threshold) 함수
- [x] 파일: `src/lib/utils/geo.ts`

### Phase 0 완료 조건
```typescript
// 이 인터페이스가 완성되어야 세션 A, B, C 시작 가능
interface MapState {
  isDetailPanelOpen: boolean
  hoveredRestaurantId: string | null
  shouldRefreshMarkers: boolean
  lastSearchCenter: Coordinates | null
  openDetailPanel: (restaurant: Restaurant) => void
  closeDetailPanel: () => void
  // ... 기존 상태/액션
}

function haversineDistance(coord1: Coordinates, coord2: Coordinates): number
```

---

## [ ] 세션 A: 상세 패널 + 목록 연동
> **담당 파일**: `RestaurantDetailPanel.tsx`, `RestaurantCard.tsx`, `RestaurantList.tsx`
> **수정 금지**: `MapCluster.tsx`, `MapOverlay.tsx`, `page.tsx 레이아웃`, `SearchHereButton.tsx`

### [ ] A-1. RestaurantDetailPanel 컴포넌트 구현

#### [ ] A-1-1. 패널 기본 구조
- [ ] 테스트: 컴포넌트 렌더링 스냅샷 테스트
- [ ] 구현: 패널 컨테이너 (w-[340px], h-full, overflow-y-auto)
- [ ] 구현: 헤더 (닫기 버튼, 공유 버튼, 즐겨찾기 버튼)
- [ ] 구현: 이미지 영역 (대표 이미지, aspect-video)
- [ ] 파일: `src/components/restaurant/RestaurantDetailPanel.tsx`

#### [ ] A-1-2. 패널 정보 섹션
- [ ] 구현: 기본 정보 (이름, 평점, 카테고리, 거리)
- [ ] 구현: 뱃지 (미쉐린, 블루리본)
- [ ] 구현: 상세 정보 (주소, 전화, 영업시간)
- [ ] 구현: 메뉴 미리보기 (최대 3개)
- [ ] 구현: "상세 페이지로 이동" CTA 버튼
- [ ] 파일: `src/components/restaurant/RestaurantDetailPanel.tsx`

#### [ ] A-1-3. 패널 애니메이션
- [ ] 구현: slide-in 애니메이션 (translate-x, 200ms ease-out)
- [ ] 구현: slide-out 애니메이션 (150ms ease-in)
- [ ] 구현: Tailwind transition 또는 framer-motion
- [ ] 파일: `src/components/restaurant/RestaurantDetailPanel.tsx`

#### [ ] A-1-4. 패널 닫기 처리
- [ ] 테스트: 닫기 동작 테스트
- [ ] 구현: X 버튼 클릭 시 closeDetailPanel()
- [ ] 구현: ESC 키 입력 시 닫기 (useEffect keydown)
- [ ] 구현: 닫을 때 clearSelectedRestaurant()
- [ ] 파일: `src/components/restaurant/RestaurantDetailPanel.tsx`

---

### [ ] A-2. 목록 선택 상태 시각화

#### [ ] A-2-1. RestaurantCard 스타일 확장
- [ ] 테스트: 상태별 스타일 렌더링 테스트
- [ ] 구현: isSelected prop 추가
- [ ] 구현: 기본 상태 스타일 (현재 유지)
- [ ] 구현: 호버 상태 스타일 (bg-gray-50)
- [ ] 구현: 선택 상태 스타일 (border-l-4 border-blue-500 bg-blue-50)
- [ ] 파일: `src/components/restaurant/RestaurantCard.tsx`

#### [ ] A-2-2. RestaurantList scrollToItem
- [ ] 테스트: scrollToItem 동작 테스트
- [ ] 구현: scrollToItem(restaurantId) 메서드 추가
- [ ] 구현: 가상화 리스트에서 해당 인덱스로 스크롤
- [ ] 구현: scrollIntoView with smooth behavior
- [ ] 파일: `src/components/restaurant/RestaurantList.tsx`

#### [ ] A-2-3. selectedRestaurantId 구독
- [ ] 구현: RestaurantList에서 mapStore 구독
- [ ] 구현: 선택된 항목에 isSelected=true 전달
- [ ] 파일: `src/components/restaurant/RestaurantList.tsx`

---

### [ ] A-3. 목록 클릭/호버 핸들러

#### [ ] A-3-1. RestaurantCard 클릭 핸들러
- [ ] 테스트: 클릭 시 상태 변경 테스트
- [ ] 구현: onClick prop 추가 (외부에서 주입)
- [ ] 구현: 카드 전체 클릭 가능 (cursor-pointer)
- [ ] 파일: `src/components/restaurant/RestaurantCard.tsx`

#### [ ] A-3-2. RestaurantCard 호버 핸들러
- [ ] 테스트: 호버 시 상태 변경 테스트
- [ ] 구현: onMouseEnter → setHoveredRestaurantId(id)
- [ ] 구현: onMouseLeave → setHoveredRestaurantId(null)
- [ ] 파일: `src/components/restaurant/RestaurantCard.tsx`

#### [ ] A-3-3. 키보드 네비게이션
- [ ] 테스트: 방향키 이동 테스트
- [ ] 구현: RestaurantList에 tabIndex, role="listbox"
- [ ] 구현: ↑↓ 키로 포커스 이동
- [ ] 구현: Enter로 선택
- [ ] 파일: `src/components/restaurant/RestaurantList.tsx`

---

## [ ] 세션 B: 지도 인터랙션
> **담당 파일**: `MapCluster.tsx`, `MapMarker.tsx`, `MapOverlay.tsx`, `SearchHereButton.tsx`, `MapContainer.tsx`
> **수정 금지**: `RestaurantDetailPanel.tsx`, `RestaurantCard.tsx`, `EmptyState.tsx`, `page.tsx 레이아웃`

### [ ] B-1. 마커 클릭 이벤트 연결

#### [ ] B-1-1. MapCluster onMarkerClick 핸들러
- [ ] 테스트: 마커 클릭 시 콜백 호출 테스트
- [ ] 구현: onMarkerClick 콜백에서 restaurant 데이터 전달
- [ ] 구현: 클릭 시 setSelectedRestaurant(restaurant)
- [ ] 파일: `src/components/map/MapCluster.tsx`

#### [ ] B-1-2. 지도 panTo 구현
- [ ] 테스트: panTo 동작 테스트
- [ ] 구현: 클릭한 마커 좌표로 panTo
- [ ] 구현: 오프셋 적용 (상세 패널 너비/2 = 170px 픽셀→경도 변환)
- [ ] 구현: 부드러운 애니메이션 (duration: 300)
- [ ] 파일: `src/components/map/MapContainer.tsx`, `MapCluster.tsx`

---

### [ ] B-2. InfoWindow (MapOverlay) 연동

#### [ ] B-2-1. 마커 클릭 시 InfoWindow 표시
- [ ] 테스트: InfoWindow 표시/숨김 테스트
- [ ] 구현: selectedRestaurant 변경 시 MapOverlay 렌더링
- [ ] 구현: 기존 InfoWindow 닫고 새로 열기
- [ ] 파일: `src/components/map/MapCluster.tsx`

#### [ ] B-2-2. InfoWindow 내용
- [ ] 구현: 이름 (font-semibold)
- [ ] 구현: 카테고리 배지
- [ ] 구현: 평점 (⭐ + 숫자)
- [ ] 구현: 최대 너비 200px, 간결한 스타일
- [ ] 파일: `src/components/map/MapOverlay.tsx`

#### [ ] B-2-3. InfoWindow 닫기
- [ ] 구현: X 버튼 클릭 시 닫기
- [ ] 구현: 다른 마커 클릭 시 기존 닫기
- [ ] 구현: 지도 클릭 시 닫기 (옵션)
- [ ] 파일: `src/components/map/MapOverlay.tsx`

---

### [ ] B-3. 마커 상태별 스타일

#### [ ] B-3-1. 기본/호버/선택 마커 스타일
- [ ] 테스트: 마커 스타일 변경 테스트
- [ ] 구현: 기본 상태 - 카테고리별 색상 아이콘 (24x24)
- [ ] 구현: 호버 상태 - 이름 툴팁 표시
- [ ] 구현: 선택 상태 - 크기 확대 (32x32) + 강조 테두리
- [ ] 파일: `src/components/map/MapMarker.tsx`

#### [ ] B-3-2. hoveredRestaurantId 마커 강조
- [ ] 구현: mapStore의 hoveredRestaurantId 구독
- [ ] 구현: 해당 마커 bounce 또는 scale 애니메이션
- [ ] 파일: `src/components/map/MapMarker.tsx`, `MapCluster.tsx`

---

### [ ] B-4. "여기 음식점 보기" 버튼

#### [ ] B-4-1. onBoundsChanged 핸들러
- [ ] 테스트: 바운드 변경 감지 테스트
- [ ] 구현: MapContainer에서 bounds 변경 이벤트 감지
- [ ] 구현: 새 중심 좌표와 lastSearchCenter 거리 계산
- [ ] 구현: 500m 초과 시 setShouldRefreshMarkers(true)
- [ ] 파일: `src/components/map/MapContainer.tsx`

#### [ ] B-4-2. SearchHereButton 컴포넌트
- [ ] 테스트: 버튼 렌더링 및 클릭 테스트
- [ ] 구현: 지도 하단 중앙에 absolute 배치
- [ ] 구현: 스타일 (bg-white/90, shadow-lg, rounded-full, px-4 py-2)
- [ ] 구현: "여기 음식점 보기" 텍스트 + RefreshCw 아이콘
- [ ] 구현: shouldRefreshMarkers=true 일 때만 표시
- [ ] 구현: fade-in 애니메이션 (opacity transition)
- [ ] 파일: `src/components/map/SearchHereButton.tsx`

#### [ ] B-4-3. 버튼 클릭 시 API 호출
- [ ] 테스트: 클릭 → API → 상태 업데이트 테스트
- [ ] 구현: 클릭 시 현재 중심 좌표로 useNearbyRestaurants 트리거
- [ ] 구현: 로딩 상태 (버튼 내 스피너, disabled)
- [ ] 구현: 성공 시 setShouldRefreshMarkers(false)
- [ ] 구현: 성공 시 setLastSearchCenter(currentCenter)
- [ ] 파일: `src/components/map/SearchHereButton.tsx`

#### [ ] B-4-4. 기존 자동 호출 로직 수정
- [ ] 구현: useMapMarkers 디바운스 자동 호출 제거/비활성화
- [ ] 구현: 초기 로딩 시에만 자동 호출 유지
- [ ] 구현: refetch를 SearchHereButton에서만 트리거
- [ ] 파일: `src/lib/hooks/map/useMapMarkers.ts`

---

## [ ] 세션 C: 레이아웃 + 공통 컴포넌트
> **담당 파일**: `page.tsx`, `FloatingCategoryFilter.tsx`, `EmptyState.tsx`, `ErrorState.tsx`
> **수정 금지**: `RestaurantDetailPanel.tsx`, `MapCluster.tsx`, `MapMarker.tsx`

### [ ] C-1. 메인 레이아웃 재구성

#### [ ] C-1-1. 3단 구조 레이아웃
- [ ] 테스트: 레이아웃 스냅샷 테스트
- [ ] 구현: flex 구조 (목록 w-[280px] | 상세 w-[340px] | 지도 flex-1)
- [ ] 구현: 상세 패널 영역 조건부 렌더링 (isDetailPanelOpen)
- [ ] 구현: 상세 패널 없을 때: 목록 + 지도 2단
- [ ] 파일: `src/app/(main)/page.tsx`

#### [ ] C-1-2. 기존 카테고리 필터 영역 제거
- [ ] 구현: 좌측 패널 상단 카테고리 필터 제거
- [ ] 구현: 목록만 남기고 검색바 + 목록 구조로 단순화
- [ ] 파일: `src/app/(main)/page.tsx`

#### [ ] C-1-3. 반응형 처리
- [ ] 구현: 1280px 미만 시 상세 패널 오버레이 또는 축소
- [ ] 구현: 768px 미만 시 기존 모바일 레이아웃 유지
- [ ] 파일: `src/app/(main)/page.tsx`

---

### [ ] C-2. FloatingCategoryFilter 구현

#### [ ] C-2-1. Floating 필터 컴포넌트
- [ ] 테스트: 필터 렌더링 및 선택 테스트
- [ ] 구현: 지도 좌측 상단에 absolute 배치 (top-4 left-4)
- [ ] 구현: 카테고리 칩 (전체, 한식, 일식, 중식, 양식, 고기, 카페, 분식)
- [ ] 구현: 스타일 (bg-white/95, shadow-md, rounded-lg, p-2)
- [ ] 구현: 가로 스크롤 (overflow-x-auto, flex nowrap)
- [ ] 파일: `src/components/map/FloatingCategoryFilter.tsx`

#### [ ] C-2-2. 필터 상태 연동
- [ ] 구현: selectedCategory 상태 연결
- [ ] 구현: 선택 시 콜백 호출 (onCategoryChange)
- [ ] 구현: 선택된 카테고리 강조 스타일
- [ ] 파일: `src/components/map/FloatingCategoryFilter.tsx`

---

### [ ] C-3. 검색 API 연동

#### [ ] C-3-1. SearchBar API 연결
- [ ] 테스트: 검색 입력 → API 호출 테스트
- [ ] 구현: useSearchRestaurants 훅 연결
- [ ] 구현: 디바운스 적용 (300ms, useDeferredValue 또는 lodash)
- [ ] 구현: 검색 중 로딩 표시
- [ ] 파일: `src/app/(main)/page.tsx` (TODO 주석 해결)

#### [ ] C-3-2. 검색 결과 목록 반영
- [ ] 구현: 검색 결과를 RestaurantList에 전달
- [ ] 구현: 검색어 있을 때 nearby 대신 search 결과 표시
- [ ] 구현: 검색어 지우면 nearby로 복귀
- [ ] 파일: `src/app/(main)/page.tsx`

---

### [ ] C-4. 빈 상태 및 에러 처리

#### [ ] C-4-1. EmptyState 컴포넌트
- [ ] 테스트: 빈 상태 렌더링 테스트
- [ ] 구현: 아이콘 (MapPin 또는 SearchX)
- [ ] 구현: "이 지역에는 등록된 맛집이 없어요" 메시지
- [ ] 구현: "다른 지역을 탐색해 보세요" 서브 메시지
- [ ] 파일: `src/components/common/EmptyState.tsx`

#### [ ] C-4-2. FilterEmptyState 컴포넌트
- [ ] 테스트: 필터 빈 상태 렌더링 테스트
- [ ] 구현: "조건에 맞는 맛집이 없어요" 메시지
- [ ] 구현: "필터 초기화" 버튼
- [ ] 구현: onReset 콜백 prop
- [ ] 파일: `src/components/common/FilterEmptyState.tsx`

#### [ ] C-4-3. ErrorState 컴포넌트
- [ ] 테스트: 에러 상태 및 재시도 테스트
- [ ] 구현: 에러 아이콘 (AlertCircle)
- [ ] 구현: "문제가 발생했어요" 메시지
- [ ] 구현: "다시 시도" 버튼
- [ ] 구현: onRetry 콜백 prop
- [ ] 파일: `src/components/common/ErrorState.tsx`

---

## [ ] Phase 통합: 양방향 연동 + 테스트 (모든 세션 완료 후)
> **단일 세션에서 진행** - 세션 A, B, C 결과물 연결

### [ ] 통합-1. 마커-목록-상세 패널 연동

#### [ ] 통합-1-1. 마커 클릭 → 목록 스크롤 + 상세 패널
- [ ] 구현: page.tsx에서 onMarkerClick 핸들러 작성
- [ ] 구현: setSelectedRestaurant + openDetailPanel
- [ ] 구현: RestaurantList.scrollToItem 호출
- [ ] 파일: `src/app/(main)/page.tsx`

#### [ ] 통합-1-2. 목록 클릭 → 마커 이동 + InfoWindow
- [ ] 구현: page.tsx에서 onCardClick 핸들러 작성
- [ ] 구현: setSelectedRestaurant + openDetailPanel
- [ ] 구현: 지도 panTo 트리거 (mapRef 또는 상태)
- [ ] 파일: `src/app/(main)/page.tsx`

#### [ ] 통합-1-3. 목록 호버 → 마커 강조
- [ ] 구현: page.tsx에서 onCardHover 핸들러 작성
- [ ] 구현: setHoveredRestaurantId 연결
- [ ] 파일: `src/app/(main)/page.tsx`

---

### [ ] 통합-2. 마이크로 인터랙션

#### [ ] 통합-2-1. 마커 등장 애니메이션
- [ ] 구현: 마커 추가 시 drop 애니메이션
- [ ] 구현: stagger 효과 (50ms 간격)
- [ ] 파일: `src/components/map/MapMarker.tsx`

#### [ ] 통합-2-2. 버튼 클릭 피드백
- [ ] 구현: SearchHereButton active:scale-95
- [ ] 구현: 로딩 중 스피너 교체
- [ ] 파일: `src/components/map/SearchHereButton.tsx`

---

### [ ] 통합-3. 테스트 및 QA

#### [ ] 통합-3-1. E2E 인터랙션 테스트
- [ ] 테스트: 목록 클릭 → 마커 이동 → 상세 패널 플로우
- [ ] 테스트: 마커 클릭 → 목록 스크롤 → 상세 패널 플로우
- [ ] 테스트: "여기 음식점 보기" → API → 갱신 플로우
- [ ] 테스트: 검색 → 결과 표시 → 선택 플로우
- [ ] 파일: `src/__tests__/e2e/map-interaction.test.tsx`

#### [ ] 통합-3-2. 반응형 테스트
- [ ] 확인: 데스크톱 (≥1280px) 3단 레이아웃
- [ ] 확인: 태블릿 (768-1279px) 레이아웃 조정
- [ ] 확인: 상세 패널 오픈/닫기 시 레이아웃 변화

#### [ ] 통합-3-3. 성능 프로파일링
- [ ] 확인: React DevTools 불필요한 리렌더링 체크
- [ ] 확인: 마커 100개 이상 성능 확인
- [ ] 확인: 메모리 누수 (InfoWindow 생성/삭제)

#### [ ] 통합-3-4. Lighthouse 접근성
- [ ] 확인: 접근성 점수 90점 이상
- [ ] 수정: 발견된 이슈 해결

---

## 파일 목록

### 신규 파일
| 파일 | 담당 세션 |
|------|----------|
| `src/components/restaurant/RestaurantDetailPanel.tsx` | A |
| `src/components/map/SearchHereButton.tsx` | B |
| `src/components/map/FloatingCategoryFilter.tsx` | C |
| `src/components/common/EmptyState.tsx` | C |
| `src/components/common/FilterEmptyState.tsx` | C |
| `src/components/common/ErrorState.tsx` | C |
| `src/lib/utils/geo.ts` | Phase 0 |
| `src/__tests__/e2e/map-interaction.test.tsx` | 통합 |

### 수정 파일
| 파일 | 담당 세션 |
|------|----------|
| `src/lib/stores/mapStore.ts` | Phase 0 |
| `src/components/restaurant/RestaurantCard.tsx` | A |
| `src/components/restaurant/RestaurantList.tsx` | A |
| `src/components/map/MapCluster.tsx` | B |
| `src/components/map/MapMarker.tsx` | B |
| `src/components/map/MapOverlay.tsx` | B |
| `src/components/map/MapContainer.tsx` | B |
| `src/lib/hooks/map/useMapMarkers.ts` | B |
| `src/app/(main)/page.tsx` | C (레이아웃), 통합 (연동) |

---

## 메모
- **Phase 0 필수 선행**: mapStore 확장 + haversine 유틸 완료 전 다른 세션 시작 금지
- **파일 충돌 주의**: 각 세션은 담당 파일만 수정, 표에 명시된 담당 세션 확인
- **page.tsx 분리**: 레이아웃은 세션 C, 연동 로직은 통합 Phase에서 담당
- **스킬 참조 필수**: `/vercel-react-best-practices`, `/web-design-guidelines`
- 상세 패널 오프셋: 170px (패널 너비 340px / 2)
- "여기 음식점 보기" 임계값: 500m (haversine 거리)
