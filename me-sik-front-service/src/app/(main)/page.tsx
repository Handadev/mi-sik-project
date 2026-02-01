'use client'

import { Suspense, useState, useMemo } from 'react'
import dynamic from 'next/dynamic'
import { Search } from 'lucide-react'
import { Input } from '@/components/ui/input'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { RestaurantList, RestaurantListSkeleton } from '@/components/restaurant'
import { RecommendationSectionSkeleton } from '@/components/recommendation'
import MapSkeleton from '@/components/map/MapSkeleton'
import { useGeolocation, DEFAULT_POSITION } from '@/lib/hooks/useGeolocation'
import { useMapMarkers } from '@/lib/hooks/map/useMapMarkers'
import { useNearbyRestaurants } from '@/lib/hooks/useRestaurants'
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

const CATEGORIES = [
  '전체',
  '한식',
  '일식',
  '중식',
  '양식',
  '고기',
  '카페',
  '분식',
]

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
  } = useNearbyRestaurants({
    lat: mapCenter.lat,
    lng: mapCenter.lng,
    radius: 3000,
    category: mainCategory,
    size: 20,
  })

  const filteredRestaurants = restaurantData?.restaurants ?? []

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault()
    // TODO: 실제 검색 API 연동
    console.log('Search:', searchQuery)
  }

  return (
    <div className="flex h-full flex-col lg:flex-row">
      {/* 왼쪽 패널: 검색 + 목록 */}
      <div className="flex w-full flex-col border-r lg:w-[400px] xl:w-[450px]">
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

        {/* 카테고리 필터 */}
        <div className="flex gap-2 overflow-x-auto border-b p-4">
          {CATEGORIES.map((category) => (
            <Badge
              key={category}
              variant={selectedCategory === category ? 'default' : 'secondary'}
              className="cursor-pointer whitespace-nowrap"
              onClick={() => setSelectedCategory(category)}
            >
              {category}
            </Badge>
          ))}
        </div>

        {/* 추천 섹션 */}
        <div className="border-b px-4">
          <HomeRecommendations />
        </div>

        {/* 레스토랑 목록 */}
        <div className="flex-1 overflow-y-auto p-4">
          <div className="mb-4 text-sm text-muted-foreground">
            {isRestaurantsLoading
              ? '맛집 검색 중...'
              : `${filteredRestaurants.length}개의 맛집`}
          </div>
          {isRestaurantsLoading ? (
            <RestaurantListSkeleton count={5} />
          ) : (
            <Suspense fallback={<RestaurantListSkeleton count={5} />}>
              <RestaurantList
                restaurants={filteredRestaurants}
                showDistance
              />
            </Suspense>
          )}
        </div>
      </div>

      {/* 오른쪽 패널: 지도 */}
      <div className="hidden flex-1 lg:block">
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
