// Recommendation Types - 개인화 추천 관련 타입 정의

import type { Restaurant } from './restaurant'

export type RecommendationType = 'personalized' | 'popular' | 'nearby'

export interface RecommendationReason {
  type: RecommendationType
  text: string
}

export interface RecommendedRestaurant extends Restaurant {
  recommendationReason: RecommendationReason
}

export interface RecommendationListResponse {
  recommendations: RecommendedRestaurant[]
  recommendationType: RecommendationType
  totalCount: number
  hasMore: boolean
}

export interface RecommendationParams {
  lat?: number
  lng?: number
  size?: number
}

export interface PopularRecommendationParams {
  size?: number
}

export interface NearbyRecommendationParams {
  lat: number
  lng: number
  radius?: number
  size?: number
}
