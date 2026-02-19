# me-sik-front-service/lib

클라이언트 공통 유틸리티, API 클라이언트, 커스텀 훅, 상태 관리.

## 디렉토리 구성

| 디렉토리 | 역할 |
|----------|------|
| `api/` | Axios 기반 API 클라이언트 및 도메인별 API 함수 |
| `auth/` | 토큰 갱신 로직 |
| `hooks/` | React Query 기반 커스텀 훅 |
| `stores/` | Zustand 전역 상태 |
| `map/` | Naver Maps 스크립트 로더 |
| `utils/` | 공통 유틸리티 함수 |
| `validations/` | Zod 스키마 (폼 유효성 검사) |
| `constants/` | 상수 정의 (마커 스타일 등) |
| `mocks/` | 개발용 목 데이터 |

## api/ 패턴

```typescript
// client.ts: Axios 인스턴스 + 인터셉터 (토큰 자동 첨부/갱신)
// 도메인별 함수: restaurant.ts, review.ts, user.ts, auth.ts
export const getRestaurants = (params: SearchRequest) =>
  client.get<ApiResponse<RestaurantListResponse>>('/api/v1/restaurants', { params })
```

## hooks/ 패턴

```typescript
// React Query 기반 (useQuery / useMutation / useInfiniteQuery)
export const useRestaurants = (params: SearchRequest) =>
  useQuery({ queryKey: ['restaurants', params], queryFn: () => getRestaurants(params) })
```

## stores/ 패턴

```typescript
// Zustand: mapStore (지도 상태), filterStore (필터 상태)
const useMapStore = create<MapState>((set) => ({
  viewport: null,
  setViewport: (v) => set({ viewport: v }),
}))
```

## 주의사항

- API 에러: `QueryCache/MutationCache` 글로벌 에러 토스트로 처리
- `hooks/map/`: 지도 전용 훅 서브디렉토리 (useMapMarkers 등)
- `utils.ts` (루트): shadcn `cn()` 유틸리티
