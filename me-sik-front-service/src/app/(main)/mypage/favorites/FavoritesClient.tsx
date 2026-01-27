'use client'

import { useState, useMemo, useCallback } from 'react'
import { Star } from 'lucide-react'
import { RestaurantCard } from '@/components/restaurant/RestaurantCard'
import { FavoriteButton } from '@/components/restaurant/FavoriteButton'
import { getMockFavorites } from '@/lib/mocks/favorites'
import type { FavoriteRestaurant } from '@/types/restaurant'

type SortBy = 'recent' | 'name'

interface FavoritesClientProps {
  initialFavorites?: FavoriteRestaurant[]
}

export function FavoritesClient({ initialFavorites }: FavoritesClientProps) {
  // Mock 데이터 또는 전달받은 초기 데이터 사용
  const [favorites, setFavorites] = useState<FavoriteRestaurant[]>(
    () => initialFavorites ?? getMockFavorites()
  )
  const [sortBy, setSortBy] = useState<SortBy>('recent')

  // useMemo로 정렬된 목록 계산 (rerender-derived-state-no-effect)
  const sortedFavorites = useMemo(
    () =>
      [...favorites].sort((a, b) =>
        sortBy === 'name'
          ? a.name.localeCompare(b.name)
          : new Date(b.favoritedAt).getTime() - new Date(a.favoritedAt).getTime()
      ),
    [favorites, sortBy]
  )

  // 즐겨찾기 해제 핸들러
  const handleFavoriteToggle = useCallback(
    async (restaurantId: string, isFavorited: boolean) => {
      if (!isFavorited) {
        // 즐겨찾기 해제
        setFavorites((prev) => prev.filter((r) => r.id !== restaurantId))
      }
      // 실제 API 연동 시 여기에 추가
    },
    []
  )

  // Empty State
  if (sortedFavorites.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center py-16 text-center">
        <Star className="mb-4 h-12 w-12 text-muted-foreground" aria-hidden="true" />
        <p className="text-lg text-muted-foreground">
          즐겨찾기한 맛집이 없습니다
        </p>
        <p className="mt-2 text-sm text-muted-foreground">
          마음에 드는 맛집을 즐겨찾기에 추가해보세요
        </p>
      </div>
    )
  }

  return (
    <div>
      {/* 정렬 옵션 */}
      <div className="mb-4 flex items-center justify-between">
        <p className="text-sm text-muted-foreground">
          총 {sortedFavorites.length}개
        </p>
        <select
          value={sortBy}
          onChange={(e) => setSortBy(e.target.value as SortBy)}
          className="rounded-md border border-input bg-background px-3 py-2 text-sm focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
          aria-label="정렬 순서"
        >
          <option value="recent">추가순</option>
          <option value="name">이름순</option>
        </select>
      </div>

      {/* 레스토랑 목록 */}
      <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
        {sortedFavorites.map((restaurant) => (
          <div key={restaurant.id} className="relative">
            <RestaurantCard restaurant={restaurant} />
            {/* 즐겨찾기 버튼 오버레이 */}
            <div className="absolute right-4 top-4">
              <FavoriteButton
                restaurantId={restaurant.id}
                initialFavorited={true}
                onToggle={handleFavoriteToggle}
              />
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
