'use client'

import { Suspense, useState, useMemo } from 'react'
import dynamic from 'next/dynamic'
import { Search } from 'lucide-react'
import { Input } from '@/components/ui/input'
import { Button } from '@/components/ui/button'
import { RestaurantList, RestaurantListSkeleton } from '@/components/restaurant'
import { RecommendationSectionSkeleton } from '@/components/recommendation'
import { EmptyState, FilterEmptyState, ErrorState } from '@/components/common'
import { FloatingCategoryFilter } from '@/components/map/FloatingCategoryFilter'
import MapSkeleton from '@/components/map/MapSkeleton'
import { useGeolocation, DEFAULT_POSITION } from '@/lib/hooks/useGeolocation'
import { useDebounce } from '@/lib/hooks/useDebounce'
import { useMapMarkers } from '@/lib/hooks/map/useMapMarkers'
import { useNearbyRestaurants, useSearchRestaurants } from '@/lib/hooks/useRestaurants'
import { useMapStore } from '@/lib/stores/mapStore'
import type { MainCategory } from '@/types/restaurant'
import { DEFAULT_ZOOM } from '@/lib/map'

// 지도 컴포넌트 동적 임포트 (SSR 비활성화)
const MapContainer = dynamic(
  () => import('@/components/map/MapContainer'),
  { ssr: false, loading: () => <MapSkeleton /> }
)

// 추천 컴포넌트 동적 임포트 (QueryClient 필요)
const HomeRecommendations = dynamic(
  () => import('@/components/recommendation/HomeRecommendations').then((mod) => mod.HomeRecommendations),
  { ssr: false, loading: () => <RecommendationSectionSkeleton count={3} /> }
)

// UI 카테고리 → MainCategory 매핑
const CATEGORY_TO_MAIN: Record<string, MainCategory | undefined> = {
  '전체': undefined,
  '한식': 'KOREAN',
  '일식': 'JAPANESE',
  '중식': 'CHINESE',
  '양식': 'WESTERN',
  '고기': 'MEAT',
  '카페': 'CAFE',
  '분식': 'KOREAN',
}


export default function HomePage() {
  const [searchQuery, setSearchQuery] = useState('')
  const [selectedCategory, setSelectedCategory] = useState('전체')
  const [mapZoom, setMapZoom] = useState(DEFAULT_ZOOM)

  // 검색어 디바운스 (300ms)
  const debouncedQuery = useDebounce(searchQuery, 300)
  const shouldSearch = debouncedQuery.length >= 2

  // mapStore에서 상세 패널 상태 조회
  const { isDetailPanelOpen } = useMapStore()

  // 현재 위치 조회
  const { position, isLoading: isLocationLoading } = useGeolocation()

  // 지도 중심 좌표 (위치 조회 완료 전까지 기본 위치 사용)
  const mapCenter = useMemo(() => {
    return position ?? DEFAULT_POSITION
  }, [position])

  // 위경도 기반 음식점 마커 조회
  const {
    markers,
    isLoading: isMarkersLoading,
  } = useMapMarkers({
    center: mapCenter,
    zoom: mapZoom,
    enabled: !!position, // 위치가 있을 때만 API 호출
  })

  // 주변 음식점 목록 조회 (실제 API)
  const mainCategory = CATEGORY_TO_MAIN[selectedCategory]
  const {
    data: restaurantData,
    isLoading: isRestaurantsLoading,
    error: restaurantsError,
    refetch: refetchRestaurants,
  } = useNearbyRestaurants({
    lat: mapCenter.lat,
    lng: mapCenter.lng,
    radius: 3000,
    category: mainCategory,
    size: 20,
  })

  // 검색 API (디바운스된 쿼리로 호출)
  const {
    data: searchData,
    isLoading: isSearching,
    error: searchError,
    refetch: refetchSearch,
  } = useSearchRestaurants(
    { q: debouncedQuery },
  )

  // 표시할 데이터 결정 (검색 중이면 검색 결과, 아니면 주변 맛집)
  const displayRestaurants = shouldSearch
    ? (searchData?.restaurants ?? [])
    : (restaurantData?.restaurants ?? [])

  const isLoading = shouldSearch ? isSearching : isRestaurantsLoading
  const error = shouldSearch ? searchError : restaurantsError
  const refetch = shouldSearch ? refetchSearch : refetchRestaurants

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault()
  }

  const handleResetSearch = () => {
    setSearchQuery('')
  }

  return (
    <div className="flex h-full flex-col lg:flex-row">
      {/* 목록 패널 (280px) */}
      <div className="flex w-full flex-shrink-0 flex-col overflow-hidden border-r lg:w-[280px]">
        {/* 검색바 */}
        <div className="border-b p-4">
          <form onSubmit={handleSearch} className="flex gap-2">
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
              <Input
                type="search"
                placeholder="맛집 검색..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="pl-9"
              />
            </div>
            <Button type="submit">검색</Button>
          </form>
        </div>

        {/* 추천 섹션 */}
        <div className="border-b px-4">
          <HomeRecommendations />
        </div>

        {/* 레스토랑 목록 */}
        <div className="flex-1 overflow-y-auto p-4">
          <div className="mb-4 text-sm text-muted-foreground">
            {isLoading
              ? '맛집 검색 중...'
              : shouldSearch
                ? `"${debouncedQuery}" 검색 결과 ${displayRestaurants.length}개`
                : `${displayRestaurants.length}개의 맛집`}
          </div>
          {error ? (
            <ErrorState onRetry={() => refetch()} />
          ) : isLoading ? (
            <RestaurantListSkeleton count={5} />
          ) : displayRestaurants.length === 0 ? (
            shouldSearch ? (
              <FilterEmptyState
                message={`"${debouncedQuery}"에 대한 검색 결과가 없어요`}
                onReset={handleResetSearch}
              />
            ) : (
              <EmptyState />
            )
          ) : (
            <Suspense fallback={<RestaurantListSkeleton count={5} />}>
              <RestaurantList
                restaurants={displayRestaurants}
                showDistance
              />
            </Suspense>
          )}
        </div>
      </div>

      {/* 상세 패널 (340px) - Desktop만, 조건부 렌더링 */}
      {isDetailPanelOpen && (
        <div
          data-testid="detail-panel"
          className="hidden w-[340px] flex-shrink-0 border-r lg:flex"
        >
          {/* 세션 A에서 RestaurantDetailPanel 구현 예정 */}
          <div className="flex flex-1 items-center justify-center text-muted-foreground">
            상세 패널 (세션 A)
          </div>
        </div>
      )}

      {/* 지도 영역 */}
      <div className="relative hidden flex-1 lg:flex">
        <FloatingCategoryFilter
          selectedCategory={selectedCategory}
          onCategoryChange={setSelectedCategory}
          className="absolute left-4 top-4 z-10"
        />
        <MapContainer
          className="h-full w-full"
          center={mapCenter}
          zoom={mapZoom}
        />
      </div>

      {/* 모바일: 하단 지도 버튼 */}
      <div className="fixed bottom-4 left-1/2 -translate-x-1/2 lg:hidden">
        <Button variant="default" size="lg" className="rounded-full shadow-lg">
          지도 보기
        </Button>
      </div>
    </div>
  )
}
