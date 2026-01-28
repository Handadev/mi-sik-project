import type {
  RecommendedRestaurant,
  RecommendationListResponse,
} from '@/types/recommendation'
import { mockRestaurants } from './restaurant'

export const mockRecommendedRestaurants: RecommendedRestaurant[] = [
  {
    ...mockRestaurants[0],
    recommendationReason: {
      type: 'personalized',
      text: '일식을 자주 드셔서 추천해요',
    },
  },
  {
    ...mockRestaurants[1],
    recommendationReason: {
      type: 'personalized',
      text: '비슷한 취향의 사용자들이 좋아해요',
    },
  },
  {
    ...mockRestaurants[3],
    recommendationReason: {
      type: 'personalized',
      text: '최근 본 맛집과 유사해요',
    },
  },
]

export const mockPopularRecommendations: RecommendedRestaurant[] = [
  {
    ...mockRestaurants[0],
    recommendationReason: {
      type: 'popular',
      text: '이번 주 인기 맛집',
    },
  },
  {
    ...mockRestaurants[3],
    recommendationReason: {
      type: 'popular',
      text: '리뷰가 많은 맛집',
    },
  },
  {
    ...mockRestaurants[4],
    recommendationReason: {
      type: 'popular',
      text: '평점이 높은 맛집',
    },
  },
]

export const mockNearbyRecommendations: RecommendedRestaurant[] = [
  {
    ...mockRestaurants[0],
    recommendationReason: {
      type: 'nearby',
      text: '내 주변 인기 맛집',
    },
  },
  {
    ...mockRestaurants[1],
    recommendationReason: {
      type: 'nearby',
      text: '가까운 거리에 있어요',
    },
  },
]

export const mockPersonalizedResponse: RecommendationListResponse = {
  recommendations: mockRecommendedRestaurants,
  recommendationType: 'personalized',
  totalCount: mockRecommendedRestaurants.length,
  hasMore: false,
}

export const mockPopularResponse: RecommendationListResponse = {
  recommendations: mockPopularRecommendations,
  recommendationType: 'popular',
  totalCount: mockPopularRecommendations.length,
  hasMore: false,
}

export const mockNearbyResponse: RecommendationListResponse = {
  recommendations: mockNearbyRecommendations,
  recommendationType: 'nearby',
  totalCount: mockNearbyRecommendations.length,
  hasMore: false,
}

export const mockEmptyRecommendationResponse: RecommendationListResponse = {
  recommendations: [],
  recommendationType: 'personalized',
  totalCount: 0,
  hasMore: false,
}
