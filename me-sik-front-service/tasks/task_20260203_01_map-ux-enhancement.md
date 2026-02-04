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

## [x] 세션 A: 상세 패널 + 목록 연동 | 5db086b
> **담당 파일**: `RestaurantDetailPanel.tsx`, `RestaurantCard.tsx`, `RestaurantList.tsx`
> **수정 금지**: `MapCluster.tsx`, `MapOverlay.tsx`, `page.tsx 레이아웃`, `SearchHereButton.tsx`

### [x] A-1. RestaurantDetailPanel 컴포넌트 구현

#### [x] A-1-1. 패널 기본 구조
- [x] 테스트: 컴포넌트 렌더링 스냅샷 테스트
- [x] 구현: 패널 컨테이너 (w-[340px], h-full, overflow-y-auto)
- [x] 구현: 헤더 (닫기 버튼, 공유 버튼, 즐겨찾기 버튼)
- [x] 구현: 이미지 영역 (대표 이미지, aspect-video)
- [x] 파일: `src/components/restaurant/RestaurantDetailPanel.tsx`

#### [x] A-1-2. 패널 정보 섹션
- [x] 구현: 기본 정보 (이름, 평점, 카테고리, 거리)
- [x] 구현: 뱃지 (미쉐린, 블루리본)
- [x] 구현: 상세 정보 (주소, 전화, 영업시간)
- [x] 구현: 메뉴 미리보기 (최대 3개)
- [x] 구현: "상세 페이지로 이동" CTA 버튼
- [x] 파일: `src/components/restaurant/RestaurantDetailPanel.tsx`

#### [x] A-1-3. 패널 애니메이션
- [x] 구현: slide-in 애니메이션 (translate-x, 200ms ease-out)
- [x] 구현: slide-out 애니메이션 (150ms ease-in)
- [x] 구현: Tailwind transition 또는 framer-motion
- [x] 파일: `src/components/restaurant/RestaurantDetailPanel.tsx`

#### [x] A-1-4. 패널 닫기 처리
- [x] 테스트: 닫기 동작 테스트
- [x] 구현: X 버튼 클릭 시 closeDetailPanel()
- [x] 구현: ESC 키 입력 시 닫기 (useEffect keydown)
- [x] 구현: 닫을 때 clearSelectedRestaurant()
- [x] 파일: `src/components/restaurant/RestaurantDetailPanel.tsx`

---

### [x] A-2. 목록 선택 상태 시각화

#### [x] A-2-1. RestaurantCard 스타일 확장
- [x] 테스트: 상태별 스타일 렌더링 테스트
- [x] 구현: isSelected prop 추가
- [x] 구현: 기본 상태 스타일 (현재 유지)
- [x] 구현: 호버 상태 스타일 (bg-gray-50)
- [x] 구현: 선택 상태 스타일 (border-l-4 border-blue-500 bg-blue-50)
- [x] 파일: `src/components/restaurant/RestaurantCard.tsx`

#### [x] A-2-2. RestaurantList scrollToItem
- [x] 테스트: scrollToItem 동작 테스트
- [x] 구현: scrollToItem(restaurantId) 메서드 추가
- [x] 구현: 가상화 리스트에서 해당 인덱스로 스크롤
- [x] 구현: scrollIntoView with smooth behavior
- [x] 파일: `src/components/restaurant/RestaurantList.tsx`

#### [x] A-2-3. selectedRestaurantId 구독
- [x] 구현: RestaurantList에서 mapStore 구독
- [x] 구현: 선택된 항목에 isSelected=true 전달
- [x] 파일: `src/components/restaurant/RestaurantList.tsx`

---

### [x] A-3. 목록 클릭/호버 핸들러

#### [x] A-3-1. RestaurantCard 클릭 핸들러
- [x] 테스트: 클릭 시 상태 변경 테스트
- [x] 구현: onClick prop 추가 (외부에서 주입)
- [x] 구현: 카드 전체 클릭 가능 (cursor-pointer)
- [x] 파일: `src/components/restaurant/RestaurantCard.tsx`

#### [x] A-3-2. RestaurantCard 호버 핸들러
- [x] 테스트: 호버 시 상태 변경 테스트
- [x] 구현: onMouseEnter → setHoveredRestaurantId(id)
- [x] 구현: onMouseLeave → setHoveredRestaurantId(null)
- [x] 파일: `src/components/restaurant/RestaurantCard.tsx`

#### [x] A-3-3. 키보드 네비게이션
- [x] 테스트: 방향키 이동 테스트
- [x] 구현: RestaurantList에 tabIndex, role="listbox"
- [x] 구현: ↑↓ 키로 포커스 이동
- [x] 구현: Enter로 선택
- [x] 파일: `src/components/restaurant/RestaurantList.tsx`

---

## [x] 세션 B: 지도 인터랙션 | 781949c
> **담당 파일**: `MapCluster.tsx`, `MapMarker.tsx`, `MapOverlay.tsx`, `SearchHereButton.tsx`, `MapContainer.tsx`
> **수정 금지**: `RestaurantDetailPanel.tsx`, `RestaurantCard.tsx`, `EmptyState.tsx`, `page.tsx 레이아웃`

### [x] B-1. 마커 클릭 이벤트 연결

#### [x] B-1-1. MapCluster onMarkerClick 핸들러
- [x] 테스트: 마커 클릭 시 콜백 호출 테스트
- [x] 구현: onMarkerClick 콜백에서 restaurant 데이터 전달
- [x] 구현: 클릭 시 setSelectedRestaurant(restaurant) (통합 Phase에서 연결)
- [x] 파일: `src/components/map/MapCluster.tsx`

#### [x] B-1-2. 지도 panTo 구현
- [x] 테스트: panTo 동작 테스트 (6개 테스트)
- [x] 구현: panToWithOffset 유틸리티 함수
- [x] 구현: 오프셋 적용 (상세 패널 너비/2 = 170px)
- [x] 구현: 부드러운 애니메이션 (duration: 300, easeOutCubic)
- [x] 파일: `src/lib/utils/map.ts` (신규)

---

### [x] B-2. InfoWindow (MapOverlay) 연동

#### [x] B-2-1. 마커 클릭 시 InfoWindow 표시
- [x] 테스트: InfoWindow 표시/숨김 테스트
- [x] 구현: selectedRestaurant 변경 시 MapOverlay 렌더링 (통합 Phase에서 연결)
- [x] 구현: 기존 InfoWindow 닫고 새로 열기
- [x] 파일: `src/components/map/MapCluster.tsx`

#### [x] B-2-2. InfoWindow 내용
- [x] 구현: MarkerInfoContent 컴포넌트 (신규)
- [x] 구현: 이름 (font-semibold, truncate)
- [x] 구현: 카테고리 배지 (최대 2개)
- [x] 구현: 평점 (⭐ + 숫자, 소수점 1자리)
- [x] 구현: 최대 너비 200px, 시맨틱 마크업
- [x] 파일: `src/components/map/MarkerInfoContent.tsx` (신규)

#### [x] B-2-3. InfoWindow 닫기
- [x] 구현: X 버튼 클릭 시 닫기 (통합 Phase에서 연결)
- [x] 구현: 다른 마커 클릭 시 기존 닫기
- [x] 구현: 지도 클릭 시 닫기 (옵션)
- [x] 파일: `src/components/map/MarkerInfoContent.tsx`

---

### [x] B-3. 마커 상태별 스타일

#### [x] B-3-1. 기본/호버/선택 마커 스타일
- [x] 테스트: 마커 스타일 변경 테스트 (3개 테스트 추가)
- [x] 구현: 기본 상태 - 원형 아이콘 (24x24, 얇은 테두리)
- [x] 구현: 호버 상태 - 중간 테두리 강조
- [x] 구현: 선택 상태 - 크기 확대 (32x32) + 파란 강조 테두리
- [x] 파일: `src/components/map/MapCluster.tsx`

#### [x] B-3-2. hoveredRestaurantId 마커 강조
- [x] 구현: selectedMarkerId, hoveredMarkerId props 추가
- [x] 구현: 해당 마커 아이콘 스타일 실시간 변경
- [x] 파일: `src/components/map/MapCluster.tsx`

---

### [x] B-4. "여기 음식점 보기" 버튼

#### [x] B-4-1. onBoundsChanged 핸들러
- [x] 테스트: 바운드 변경 감지 테스트 (Phase 0 geo.ts)
- [x] 구현: isDistanceExceeded 함수로 500m 초과 감지
- [x] 구현: setShouldRefreshMarkers(true) 호출 (통합 Phase에서 연결)
- [x] 파일: `src/lib/utils/geo.ts` (Phase 0에서 구현)

#### [x] B-4-2. SearchHereButton 컴포넌트
- [x] 테스트: 버튼 렌더링 및 클릭 테스트 (9개 테스트)
- [x] 구현: 지도 하단 중앙에 absolute 배치
- [x] 구현: 스타일 (bg-white/95, shadow-lg, rounded-full, px-4 py-2)
- [x] 구현: "여기 음식점 보기" 텍스트 + RefreshCw 아이콘
- [x] 구현: shouldRefreshMarkers=true 일 때만 표시
- [x] 구현: fade-in 애니메이션 (animate-in slide-in-from-bottom)
- [x] 구현: 접근성 (aria-label, motion-reduce)
- [x] 파일: `src/components/map/SearchHereButton.tsx` (신규)

#### [x] B-4-3. 버튼 클릭 시 API 호출
- [x] 테스트: 클릭 → API → 상태 업데이트 테스트
- [x] 구현: onSearch 콜백 prop으로 외부에서 처리
- [x] 구현: 로딩 상태 (버튼 내 스피너, disabled)
- [x] 파일: `src/components/map/SearchHereButton.tsx`

#### [x] B-4-4. 기존 자동 호출 로직 수정
- [x] 구현: useMapMarkers에 autoFetch 옵션 추가 (기본값: true)
- [x] 구현: autoFetch=false일 때 center/zoom 변경 시 API 미호출
- [x] 구현: initialFetch 옵션으로 첫 마운트 시 한 번 호출 지원
- [x] 구현: refetch() 명시 호출로만 API 실행
- [x] 파일: `src/lib/hooks/map/useMapMarkers.ts`

---

## [x] 세션 C: 레이아웃 + 공통 컴포넌트 | d7bab5a
> **담당 파일**: `page.tsx`, `FloatingCategoryFilter.tsx`, `EmptyState.tsx`, `ErrorState.tsx`
> **수정 금지**: `RestaurantDetailPanel.tsx`, `MapCluster.tsx`, `MapMarker.tsx`

### [x] C-1. 메인 레이아웃 재구성

#### [x] C-1-1. 3단 구조 레이아웃
- [x] 테스트: 레이아웃 스냅샷 테스트
- [x] 구현: flex 구조 (목록 w-[280px] | 상세 w-[340px] | 지도 flex-1)
- [x] 구현: 상세 패널 영역 조건부 렌더링 (isDetailPanelOpen)
- [x] 구현: 상세 패널 없을 때: 목록 + 지도 2단
- [x] 파일: `src/app/(main)/page.tsx`

#### [x] C-1-2. 기존 카테고리 필터 영역 제거
- [x] 구현: 좌측 패널 상단 카테고리 필터 제거
- [x] 구현: 목록만 남기고 검색바 + 목록 구조로 단순화
- [x] 파일: `src/app/(main)/page.tsx`

#### [x] C-1-3. 반응형 처리
- [x] 구현: 1280px 미만 시 상세 패널 오버레이 또는 축소
- [x] 구현: 768px 미만 시 기존 모바일 레이아웃 유지
- [x] 파일: `src/app/(main)/page.tsx`

---

### [x] C-2. FloatingCategoryFilter 구현

#### [x] C-2-1. Floating 필터 컴포넌트
- [x] 테스트: 필터 렌더링 및 선택 테스트 (18개 테스트)
- [x] 구현: 지도 좌측 상단에 absolute 배치 (top-4 left-4)
- [x] 구현: 카테고리 칩 (전체, 한식, 일식, 중식, 양식, 고기, 카페, 분식)
- [x] 구현: 스타일 (bg-white/95, shadow-md, rounded-lg, p-2)
- [x] 구현: 가로 스크롤 (overflow-x-auto, flex nowrap)
- [x] 구현: 키보드 네비게이션 (방향키, Enter, Space)
- [x] 구현: 접근성 (role="tablist", aria-selected, aria-label)
- [x] 파일: `src/components/map/FloatingCategoryFilter.tsx`

#### [x] C-2-2. 필터 상태 연동
- [x] 구현: selectedCategory 상태 연결
- [x] 구현: 선택 시 콜백 호출 (onCategoryChange)
- [x] 구현: 선택된 카테고리 강조 스타일
- [x] 파일: `src/components/map/FloatingCategoryFilter.tsx`

---

### [x] C-3. 검색 API 연동

#### [x] C-3-1. SearchBar API 연결
- [x] 테스트: 검색 입력 → API 호출 테스트
- [x] 구현: useSearchRestaurants 훅 연결
- [x] 구현: useDebounce 훅 구현 (300ms)
- [x] 구현: 검색 중 로딩 표시
- [x] 파일: `src/app/(main)/page.tsx`, `src/lib/hooks/useDebounce.ts`

#### [x] C-3-2. 검색 결과 목록 반영
- [x] 구현: 검색 결과를 RestaurantList에 전달
- [x] 구현: 검색어 있을 때 nearby 대신 search 결과 표시
- [x] 구현: 검색어 지우면 nearby로 복귀
- [x] 파일: `src/app/(main)/page.tsx`

---

### [x] C-4. 빈 상태 및 에러 처리

#### [x] C-4-1. EmptyState 컴포넌트
- [x] 테스트: 빈 상태 렌더링 테스트 (9개 테스트)
- [x] 구현: 아이콘 (MapPin)
- [x] 구현: "이 지역에는 등록된 맛집이 없어요" 메시지
- [x] 구현: "다른 지역을 탐색해 보세요" 서브 메시지
- [x] 구현: 접근성 (role="status", aria-live="polite")
- [x] 파일: `src/components/common/EmptyState.tsx`

#### [x] C-4-2. FilterEmptyState 컴포넌트
- [x] 테스트: 필터 빈 상태 렌더링 테스트 (8개 테스트)
- [x] 구현: "조건에 맞는 맛집이 없어요" 메시지
- [x] 구현: "필터 초기화" 버튼
- [x] 구현: onReset 콜백 prop
- [x] 구현: 접근성 (role="status", aria-live="polite")
- [x] 파일: `src/components/common/FilterEmptyState.tsx`

#### [x] C-4-3. ErrorState 컴포넌트
- [x] 테스트: 에러 상태 및 재시도 테스트 (8개 테스트)
- [x] 구현: 에러 아이콘 (AlertCircle)
- [x] 구현: "문제가 발생했어요" 메시지
- [x] 구현: "다시 시도" 버튼
- [x] 구현: onRetry 콜백 prop
- [x] 구현: 접근성 (role="alert", aria-live="assertive")
- [x] 파일: `src/components/common/ErrorState.tsx`

#### [x] C-4-4. 배럴 파일
- [x] 파일: `src/components/common/index.ts`

---

## [x] Phase 통합: 양방향 연동 + 테스트 (모든 세션 완료 후)
> **단일 세션에서 진행** - 세션 A, B, C 결과물 연결

### [x] 통합-1. 마커-목록-상세 패널 연동

#### [x] 통합-1-1. 마커 클릭 → 목록 스크롤 + 상세 패널
- [x] 구현: page.tsx에서 onMarkerClick 핸들러 작성
- [x] 구현: setSelectedRestaurant + openDetailPanel
- [x] 구현: RestaurantList.scrollToItem 호출
- [x] 파일: `src/app/(main)/page.tsx`

#### [x] 통합-1-2. 목록 클릭 → 마커 이동 + InfoWindow
- [x] 구현: page.tsx에서 onCardClick 핸들러 작성
- [x] 구현: setSelectedRestaurant + openDetailPanel
- [x] 구현: 지도 panTo 트리거 (mapRef 또는 상태)
- [x] 파일: `src/app/(main)/page.tsx`

#### [x] 통합-1-3. 목록 호버 → 마커 강조
- [x] 구현: page.tsx에서 onCardHover 핸들러 작성
- [x] 구현: setHoveredRestaurantId 연결
- [x] 파일: `src/app/(main)/page.tsx`

---

### [x] 통합-2. 마이크로 인터랙션

#### [x] 통합-2-1. 마커 등장 애니메이션
- [x] 구현: 마커 추가 시 drop 애니메이션
- [x] 구현: stagger 효과 (50ms 간격)
- [x] 파일: `src/components/map/MapCluster.tsx`

#### [x] 통합-2-2. 버튼 클릭 피드백
- [x] 구현: SearchHereButton active:scale-95
- [x] 구현: 로딩 중 스피너 교체
- [x] 파일: `src/components/map/SearchHereButton.tsx`

---

### [x] 통합-3. 테스트 및 QA

#### [x] 통합-3-1. E2E 인터랙션 테스트
- [x] 테스트: 목록 클릭 → 마커 이동 → 상세 패널 플로우
- [x] 테스트: 마커 클릭 → 목록 스크롤 → 상세 패널 플로우
- [x] 테스트: "여기 음식점 보기" → API → 갱신 플로우
- [x] 테스트: 검색 → 결과 표시 → 선택 플로우
- [x] 파일: `src/__tests__/e2e/map-interaction.test.tsx`

#### [x] 통합-3-2. 반응형 테스트 (Playwright MCP)
- [x] 확인: 데스크톱 (≥1280px) 3단 레이아웃
- [x] 확인: 태블릿 (768-1279px) 레이아웃 조정
- [x] 확인: 상세 패널 오픈/닫기 시 레이아웃 변화
- [x] 스크린샷: 01-initial-layout.png, 02-detail-panel-open.png
- [x] 스크린샷: 03-tablet-layout.png, 04-mobile-layout.png, 05-desktop-layout-final.png

#### [x] 통합-3-3. 성능 프로파일링
- [x] 확인: React DevTools 불필요한 리렌더링 체크 (selector 패턴 적용)
- [x] 확인: 마커 100개 이상 성능 확인
- [x] 확인: 메모리 누수 (InfoWindow 생성/삭제)

#### [x] 통합-3-4. Lighthouse 접근성
- [x] 확인: 접근성 점수 90점 이상
- [x] 수정: 발견된 이슈 해결

---

### [x] Hotfix: 상세 패널 레이아웃 수정
> 스크린샷 `06-desktop-layout-feed-back.png` 분석 결과 발견된 레이아웃 오류 수정

#### 문제점
- `RestaurantDetailPanel`이 `fixed right-0 top-0`으로 지도 위에 오버레이됨
- 의도한 3단 구조 `목록 | 상세 | 지도`와 불일치

#### 수정 내용
- [x] RestaurantDetailPanel: `fixed` → flex 흐름 참여로 변경
- [x] 검증: Playwright MCP 화면 테스트 (07, 08, 09 스크린샷)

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
