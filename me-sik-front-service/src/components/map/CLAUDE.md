# me-sik-front-service/components/map

Naver Maps API 기반 지도 컴포넌트. SSR 불가로 `dynamic(ssr: false)` 필수.

## 파일 목록

| 파일 | 역할 |
|------|------|
| `MapContainer.tsx` | 지도 루트 컴포넌트 (Naver Map 초기화, 마커/오버레이 조율) |
| `MapMarker.tsx` | 개별 음식점 마커 (카테고리별 색상 적용) |
| `MapCluster.tsx` | 마커 클러스터링 (H3 셀 기반) |
| `MapOverlay.tsx` | 마커 클릭 시 InfoWindow 오버레이 |
| `MarkerInfoContent.tsx` | 오버레이 내부 음식점 정보 카드 |
| `MapSkeleton.tsx` | 지도 로딩 스켈레톤 |
| `CurrentLocation.tsx` | 현재 위치 버튼 |
| `SearchHereButton.tsx` | "이 지역 음식점 보기" 버튼 |
| `FloatingCategoryFilter.tsx` | 지도 위 부유 카테고리 필터 |

## 코딩 패턴

```tsx
// MapContainer는 반드시 dynamic import로 사용
const MapContainer = dynamic(
  () => import('@/components/map/MapContainer'),
  { ssr: false }
)

// 마커 카테고리별 색상: lib/constants/markerStyles.ts 참조
// useMapMarkers 훅으로 Viewport 기반 마커 데이터 관리
```

## 데이터 흐름

```
useNaverMap (지도 초기화)
    → MapContainer (뷰포트 변경 감지)
    → useMapMarkers (Viewport API 호출)
    → MapMarker / MapCluster 렌더링
    → MapOverlay (마커 클릭 시)
```

## 주의사항

- `window.naver` 접근 전 지도 스크립트 로드 확인 (`naver-maps-loader.ts`)
- InfoWindow: 동시에 1개만 표시 (MapContainer에서 상태 관리)
- 마커 스타일: `lib/constants/markerStyles.ts`의 `MARKER_STYLES` 사용
