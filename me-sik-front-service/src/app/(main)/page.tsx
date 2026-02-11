'use client'

import { Suspense, useState, useMemo, useRef, useCallback, useEffect } from 'react'
import dynamic from 'next/dynamic'
import { Search } from 'lucide-react'
import { Input } from '@/components/ui/input'
import { Button } from '@/components/ui/button'
import { RestaurantList, RestaurantListSkeleton, SortDropdown, FilterChips } from '@/components/restaurant'
import type { SortValue, FilterValue } from '@/components/restaurant'
import { RecommendationSectionSkeleton } from '@/components/recommendation'
import { EmptyState, FilterEmptyState, ErrorState } from '@/components/common'
import { FloatingCategoryFilter } from '@/components/map/FloatingCategoryFilter'
import { RestaurantDetailPanel } from '@/components/restaurant/RestaurantDetailPanel'
import SearchHereButton from '@/components/map/SearchHereButton'
import MapSkeleton from '@/components/map/MapSkeleton'
import { useGeolocation, DEFAULT_POSITION } from '@/lib/hooks/useGeolocation'
import { useDebounce } from '@/lib/hooks/useDebounce'
import { useMapMarkers } from '@/lib/hooks/map/useMapMarkers'
import { useViewportRestaurants, useSearchRestaurants } from '@/lib/hooks/useRestaurants'
import { useMapStore } from '@/lib/stores/mapStore'
import { panToWithOffset, DETAIL_PANEL_OFFSET } from '@/lib/utils/map'
import { isDistanceExceeded } from '@/lib/utils/geo'
import type { MainCategory, Restaurant, MapBounds, ViewportSearchParams } from '@/types/restaurant'
import type { RestaurantListRef } from '@/components/restaurant/RestaurantList'
import type { ClusterMarkerData } from '@/components/map/MapCluster'
import { DEFAULT_ZOOM } from '@/lib/map'

/** 새 검색 트리거 거리 임계값 (미터) */
const SEARCH_DISTANCE_THRESHOLD = 500

/** 줌 레벨에 따른 viewport API size 결정 */
function getViewportSize(zoom: number): number {
  if (zoom <= 12) return 20
  return 50
}

// 지도 컴포넌트 동적 임포트 (SSR 비활성화)
const MapContainer = dynamic(
  () => import('@/components/map/MapContainer'),
  { ssr: false, loading: () => <MapSkeleton /> }
)

// 마커 클러스터링 컴포넌트 동적 임포트
const MapCluster = dynamic(
  () => import('@/components/map/MapCluster'),
  { ssr: false }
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
  const [sortBy, setSortBy] = useState<SortValue>('distance')
  const [activeFilters, setActiveFilters] = useState<FilterValue[]>([])
  const [viewportPage, setViewportPage] = useState(0)

  // Refs
  const mapRef = useRef<naver.maps.Map | null>(null)
  const listRef = useRef<RestaurantListRef>(null)
  // 콜백 안정화용 refs (MapContainer 불필요 재생성 방지)
  const lastSearchCenterRef = useRef<{ lat: number; lng: number } | null>(null)
  const mapZoomRef = useRef(mapZoom)
  const mainCategoryRef = useRef<MainCategory | undefined>(undefined)

  // 검색어 디바운스 (300ms)
  const debouncedQuery = useDebounce(searchQuery, 300)
  const shouldSearch = debouncedQuery.length >= 2

  // mapStore에서 상태 조회 (selector 패턴으로 리렌더링 최적화)
  const isDetailPanelOpen = useMapStore((state) => state.isDetailPanelOpen)
  const selectedRestaurant = useMapStore((state) => state.selectedRestaurant)
  const hoveredRestaurantId = useMapStore((state) => state.hoveredRestaurantId)
  const lastSearchCenter = useMapStore((state) => state.lastSearchCenter)
  const openDetailPanel = useMapStore((state) => state.openDetailPanel)
  const closeDetailPanel = useMapStore((state) => state.closeDetailPanel)
  const setHoveredRestaurantId = useMapStore((state) => state.setHoveredRestaurantId)
  const setShouldRefreshMarkers = useMapStore((state) => state.setShouldRefreshMarkers)
  const setLastSearchCenter = useMapStore((state) => state.setLastSearchCenter)
  const mapBounds = useMapStore((state) => state.mapBounds)
  const setMapBounds = useMapStore((state) => state.setMapBounds)

  // 현재 위치 조회
  const { position, isLoading: isLocationLoading } = useGeolocation()

  // MapContainer 초기화용 중심 좌표 (geolocation 기반, 지도 팬 시 변경 안 됨)
  const initialMapCenter = useMemo(() => {
    return position ?? DEFAULT_POSITION
  }, [position])

  // 실제 지도 뷰 상태 (팬/줌 시 갱신 → useMapMarkers 트리거)
  const [mapCenter, setMapCenter] = useState<{ lat: number; lng: number }>(DEFAULT_POSITION)

  // geolocation 결과로 초기 mapCenter 동기화
  useEffect(() => {
    if (position) {
      setMapCenter(position)
    }
  }, [position])

  // 뷰포트 기반 음식점 목록/마커 조회 (초기 로드 + 버튼 클릭 시 트리거)
  const mainCategory = CATEGORY_TO_MAIN[selectedCategory]
  const [activeViewportParams, setActiveViewportParams] = useState<ViewportSearchParams | null>(null)

  // 위경도 기반 음식점 마커 조회 (항상 markers API만 사용)
  const {
    clusterMarkers,
    isLoading: isMarkersLoading,
  } = useMapMarkers({
    center: mapCenter,
    zoom: mapZoom,
    enabled: !!position,
  })
  const initialListLoadDone = useRef(false)

  // viewport 쿼리 파라미터 (size, page 포함)
  const viewportQueryParams = useMemo(() => {
    if (!activeViewportParams) return null
    return {
      ...activeViewportParams,
      size: getViewportSize(mapZoom),
      page: viewportPage,
    }
  }, [activeViewportParams, viewportPage, mapZoom])

  // 콜백 안정화용 refs 동기화
  lastSearchCenterRef.current = lastSearchCenter
  mapZoomRef.current = mapZoom
  mainCategoryRef.current = mainCategory

  // 폴백: handleMapReady에서 초기 로드 실패 시 mapBounds 변경으로 재시도
  useEffect(() => {
    if (mapBounds && !initialListLoadDone.current) {
      initialListLoadDone.current = true
      setActiveViewportParams({
        ...mapBounds,
        zoom: mapZoom,
        mainCategory,
      })
    }
  }, [mapBounds, mapZoom, mainCategory])

  const {
    data: restaurantData,
    isLoading: isRestaurantsLoading,
    error: restaurantsError,
    refetch: refetchRestaurants,
  } = useViewportRestaurants(viewportQueryParams)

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

  // 필터 토글 핸들러
  const handleFilterToggle = useCallback((filter: FilterValue) => {
    setActiveFilters((prev) =>
      prev.includes(filter)
        ? prev.filter((f) => f !== filter)
        : [...prev, filter]
    )
  }, [])

  // 지도 준비 완료 핸들러 (ref 사용으로 콜백 참조 안정화 → MapContainer 재생성 방지)
  const handleMapReady = useCallback((map: naver.maps.Map) => {
    mapRef.current = map

    // 초기 지도 뷰 상태 동기화
    const center = map.getCenter()
    const initialCenter = { lat: center.y, lng: center.x }
    setMapCenter(initialCenter)
    setMapZoom(map.getZoom())

    // 초기 검색 중심 설정
    if (!lastSearchCenterRef.current) {
      setLastSearchCenter(initialCenter)
    }

    // 초기 bounds + 목록 즉시 로드 (idle 이벤트 대기 없이)
    if (!initialListLoadDone.current) {
      const bounds = map.getBounds() as naver.maps.LatLngBounds
      const sw = bounds.getSW()
      const ne = bounds.getNE()
      const initialBounds: MapBounds = {
        swLat: sw.lat(),
        swLng: sw.lng(),
        neLat: ne.lat(),
        neLng: ne.lng(),
      }
      setMapBounds(initialBounds)
      initialListLoadDone.current = true
      setActiveViewportParams({
        ...initialBounds,
        zoom: mapZoomRef.current,
        mainCategory: mainCategoryRef.current,
      })
    }
  }, [setLastSearchCenter, setMapBounds])

  // 목록 카드 클릭 핸들러 → 상세 패널 열기 + 지도 이동
  const handleCardClick = useCallback((restaurant: Restaurant) => {
    openDetailPanel(restaurant)

    // 지도가 준비되었으면 마커 위치로 이동 (상세 패널 오프셋 적용)
    if (mapRef.current && restaurant.coordinates) {
      panToWithOffset(
        mapRef.current,
        { lat: restaurant.coordinates.latitude, lng: restaurant.coordinates.longitude },
        DETAIL_PANEL_OFFSET
      )
    }
  }, [openDetailPanel])

  // 목록 카드 호버 핸들러 → 마커 강조
  const handleCardHover = useCallback((id: string | null) => {
    setHoveredRestaurantId(id)
  }, [setHoveredRestaurantId])

  // 마커 클릭 핸들러 → 목록 스크롤 + 상세 패널 열기
  const handleMarkerClick = useCallback((markerData: ClusterMarkerData) => {
    // 마커 ID로 레스토랑 찾기
    const restaurant = displayRestaurants.find((r) => r.id === markerData.id)
    if (restaurant) {
      openDetailPanel(restaurant)
      // 목록에서 해당 항목으로 스크롤
      listRef.current?.scrollToItem(restaurant.id)
    } else {
      // 마커만 있고 목록에 없는 경우
      openDetailPanel({
        id: markerData.id,
        name: markerData.title ?? '',
        coordinates: { latitude: markerData.lat, longitude: markerData.lng },
        address: '',
        phone: null,
        foodTypes: (markerData.data as { foodTypes?: string[] })?.foodTypes ?? [],
        mainCategory: null,
        mainCategoryLabel: null,
        parkingYn: null,
        valetYn: null,
        province: 'SEOUL',
        score: null,
        operatingHour: null,
        menu: null,
        distance: null,
        avgRating: null,
        reviewCount: null,
        createdAt: '',
      } as Restaurant)
    }
  }, [displayRestaurants, openDetailPanel])

  // 지도 이동 완료 핸들러 → bounds 업데이트 + 500m 초과 시 "여기 음식점 보기" 버튼 표시
  // (ref 사용으로 콜백 참조 안정화 → MapContainer 재생성 방지)
  const handleBoundsChanged = useCallback((bounds: naver.maps.Bounds) => {
    if (!mapRef.current) return

    // bounds에서 SW/NE 좌표 추출
    const sw = (bounds as naver.maps.LatLngBounds).getSW()
    const ne = (bounds as naver.maps.LatLngBounds).getNE()
    const newBounds: MapBounds = {
      swLat: sw.lat(),
      swLng: sw.lng(),
      neLat: ne.lat(),
      neLng: ne.lng(),
    }
    setMapBounds(newBounds)

    // "여기 음식점 보기" 버튼 로직
    const newCenter = mapRef.current.getCenter()
    const currentCenter = { lat: newCenter.y, lng: newCenter.x }
    if (lastSearchCenterRef.current && isDistanceExceeded(lastSearchCenterRef.current, currentCenter, SEARCH_DISTANCE_THRESHOLD)) {
      setShouldRefreshMarkers(true)
    }
  }, [setShouldRefreshMarkers, setMapBounds])

  // "여기 음식점 보기" 클릭 핸들러
  const handleSearchHere = useCallback(async () => {
    if (!mapRef.current) return

    const center = mapRef.current.getCenter()
    const newCenter = { lat: center.y, lng: center.x }
    const newZoom = mapRef.current.getZoom()

    // 지도 뷰 상태 동기화 (→ useMapMarkers 트리거)
    setMapCenter(newCenter)
    setMapZoom(newZoom)

    // bounds 업데이트
    const bounds = mapRef.current.getBounds() as naver.maps.LatLngBounds
    const sw = bounds.getSW()
    const ne = bounds.getNE()
    const newBounds = {
      swLat: sw.lat(),
      swLng: sw.lng(),
      neLat: ne.lat(),
      neLng: ne.lng(),
    }
    setMapBounds(newBounds)

    // 목록 조회용 파라미터 설정 (이것이 useViewportRestaurants 트리거)
    setActiveViewportParams({
      ...newBounds,
      zoom: newZoom,
      mainCategory,
    })

    // 페이지 리셋
    setViewportPage(0)

    // 검색 중심 업데이트
    setLastSearchCenter(newCenter)
    setShouldRefreshMarkers(false)
  }, [setLastSearchCenter, setShouldRefreshMarkers, setMapBounds, mainCategory])

  // 페이지네이션 정보
  const pageInfo = restaurantData?.pageInfo
  const showPagination = !shouldSearch && pageInfo && pageInfo.totalPages > 1

  return (
    <div className="flex h-full flex-col lg:flex-row">
      {/* 목록 패널 (465px) */}
      <div className="flex w-full flex-shrink-0 flex-col overflow-hidden border-r lg:w-[465px]">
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

        {/* 필터 (스크롤 영역 밖) */}
        <div className="flex flex-col gap-2 px-4 pt-4 pb-2">
          <div className="flex items-center justify-between">
            <span className="text-sm text-muted-foreground">
              {isLoading
                ? '맛집 검색 중...'
                : shouldSearch
                  ? `"${debouncedQuery}" 검색 결과 ${displayRestaurants.length}개`
                  : `${displayRestaurants.length}개의 맛집`}
            </span>
            <SortDropdown value={sortBy} onChange={setSortBy} />
          </div>
          <FilterChips activeFilters={activeFilters} onToggle={handleFilterToggle} />
        </div>

        {/* 레스토랑 목록 (스크롤 영역) */}
        <div className="relative min-h-0 flex-1">
          {error ? (
            <div className="p-4">
              <ErrorState onRetry={() => refetch()} />
            </div>
          ) : isLoading ? (
            <div className="p-4">
              <RestaurantListSkeleton count={5} />
            </div>
          ) : displayRestaurants.length === 0 ? (
            <div className="p-4">
              {shouldSearch ? (
                <FilterEmptyState
                  message={`"${debouncedQuery}"에 대한 검색 결과가 없어요`}
                  onReset={handleResetSearch}
                />
              ) : (
                <EmptyState />
              )}
            </div>
          ) : (
            <Suspense fallback={<div className="p-4"><RestaurantListSkeleton count={5} /></div>}>
              <RestaurantList
                ref={listRef}
                restaurants={displayRestaurants}
                showDistance
                selectedId={selectedRestaurant?.id}
                hoveredId={hoveredRestaurantId}
                onCardClick={handleCardClick}
                onCardHover={handleCardHover}
                className="h-full"
              />
            </Suspense>
          )}

          {/* 페이지네이션 - 리스트 위에 오버레이 */}
          {showPagination && (
            <nav aria-label="페이지네이션" className="absolute bottom-0 left-0 right-0 flex items-center justify-center gap-2 border-t bg-background px-4 py-3 shadow-[0_-4px_6px_-1px_rgba(0,0,0,0.08)]">
              <button
                onClick={() => setViewportPage((p) => p - 1)}
                disabled={!pageInfo.hasPrevious}
                className="rounded-md border px-4 py-2 text-sm disabled:opacity-50"
              >
                이전
              </button>
              <span className="px-4 text-sm text-muted-foreground">
                {viewportPage + 1} / {pageInfo.totalPages}
              </span>
              <button
                onClick={() => setViewportPage((p) => p + 1)}
                disabled={!pageInfo.hasNext}
                className="rounded-md border px-4 py-2 text-sm disabled:opacity-50"
              >
                다음
              </button>
            </nav>
          )}
        </div>
      </div>

      {/* 상세 패널 (340px) - Desktop만 */}
      <RestaurantDetailPanel
        restaurant={selectedRestaurant}
        isOpen={isDetailPanelOpen}
        onClose={closeDetailPanel}
        className="hidden lg:flex"
      />

      {/* 지도 영역 */}
      <div className="relative hidden flex-1 lg:flex">
        <FloatingCategoryFilter
          selectedCategory={selectedCategory}
          onCategoryChange={setSelectedCategory}
          className="absolute left-4 top-4 z-10"
        />
        <MapContainer
          className="h-full w-full"
          center={initialMapCenter}
          zoom={DEFAULT_ZOOM}
          onMapReady={handleMapReady}
          onBoundsChanged={handleBoundsChanged}
        >
          {/* 마커 클러스터링 */}
          {mapRef.current && (
            <MapCluster
              map={mapRef.current}
              markers={clusterMarkers}
              selectedMarkerId={selectedRestaurant?.id}
              hoveredMarkerId={hoveredRestaurantId}
              onMarkerClick={handleMarkerClick}
            />
          )}
        </MapContainer>
        {/* 여기 음식점 보기 버튼 */}
        <SearchHereButton
          onSearch={handleSearchHere}
          isLoading={isMarkersLoading}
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
