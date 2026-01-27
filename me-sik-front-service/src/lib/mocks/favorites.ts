import type { FavoriteRestaurant } from '@/types/restaurant'
import { mockRestaurants } from './restaurant'

// Mock 즐겨찾기 레스토랑 데이터 (mockRestaurants 기반)
export const mockFavoriteRestaurants: FavoriteRestaurant[] = mockRestaurants.map(
  (restaurant, index) => ({
    ...restaurant,
    favoritedAt: new Date(
      Date.now() - index * 24 * 60 * 60 * 1000 // 하루씩 차이나게
    ).toISOString(),
  })
)

// 즐겨찾기 목록 조회
export function getMockFavorites(): FavoriteRestaurant[] {
  return mockFavoriteRestaurants
}

// 즐겨찾기 해제 시뮬레이션
export function removeMockFavorite(id: string): FavoriteRestaurant[] {
  return mockFavoriteRestaurants.filter((r) => r.id !== id)
}

// 즐겨찾기 추가 시뮬레이션
export function addMockFavorite(
  restaurant: FavoriteRestaurant
): FavoriteRestaurant[] {
  return [
    { ...restaurant, favoritedAt: new Date().toISOString() },
    ...mockFavoriteRestaurants,
  ]
}

// 즐겨찾기 여부 확인
export function isMockFavorited(restaurantId: string): boolean {
  return mockFavoriteRestaurants.some((r) => r.id === restaurantId)
}
