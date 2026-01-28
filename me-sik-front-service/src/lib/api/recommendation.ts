import { publicApiClient } from './client'
import type { Restaurant, PageInfo } from '@/types/restaurant'
import type {
  RecommendationListResponse,
  RecommendedRestaurant,
  PopularRecommendationParams,
  NearbyRecommendationParams,
} from '@/types/recommendation'

interface ApiResponseWrapper<T> {
  success: boolean
  data: T
}

interface BackendRestaurantListResponse {
  content: Restaurant[]
  page: PageInfo
}

function transformToRecommendations(
  response: ApiResponseWrapper<BackendRestaurantListResponse>,
  type: 'popular' | 'nearby'
): RecommendationListResponse {
  const defaultReasonText = type === 'popular' ? '인기 맛집' : '내 주변 맛집'

  const recommendations: RecommendedRestaurant[] = response.data.content.map(
    (restaurant) => ({
      ...restaurant,
      recommendationReason: {
        type,
        text: defaultReasonText,
      },
    })
  )

  return {
    recommendations,
    recommendationType: type,
    totalCount: response.data.page.totalElements,
    hasMore: response.data.page.hasNext,
  }
}

export async function getPopularRecommendations(
  params: PopularRecommendationParams = {}
): Promise<RecommendationListResponse> {
  const queryParams = new URLSearchParams()

  if (params.size !== undefined) queryParams.set('size', params.size.toString())

  const queryString = queryParams.toString()
  const endpoint = `/api/v1/restaurants/popular${queryString ? `?${queryString}` : ''}`

  const response =
    await publicApiClient<ApiResponseWrapper<BackendRestaurantListResponse>>(endpoint)
  return transformToRecommendations(response, 'popular')
}

export async function getNearbyRecommendations(
  params: NearbyRecommendationParams
): Promise<RecommendationListResponse> {
  const queryParams = new URLSearchParams()

  queryParams.set('lat', params.lat.toString())
  queryParams.set('lng', params.lng.toString())
  if (params.radius !== undefined)
    queryParams.set('radius', params.radius.toString())
  if (params.size !== undefined) queryParams.set('size', params.size.toString())

  const endpoint = `/api/v1/restaurants/nearby?${queryParams.toString()}`

  const response =
    await publicApiClient<ApiResponseWrapper<BackendRestaurantListResponse>>(endpoint)
  return transformToRecommendations(response, 'nearby')
}
