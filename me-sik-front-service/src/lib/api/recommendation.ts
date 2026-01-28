import { apiClient, publicApiClient } from './client'
import type {
  RecommendationListResponse,
  RecommendedRestaurant,
  RecommendationParams,
  PopularRecommendationParams,
  NearbyRecommendationParams,
} from '@/types/recommendation'

interface ApiResponseWrapper<T> {
  success: boolean
  data: T
}

interface BackendRecommendationResponse {
  recommendations: RecommendedRestaurant[]
  recommendationType: string
  totalCount: number
  hasMore: boolean
}

function transformResponse(
  response: ApiResponseWrapper<BackendRecommendationResponse>
): RecommendationListResponse {
  return {
    recommendations: response.data.recommendations,
    recommendationType: response.data.recommendationType as RecommendationListResponse['recommendationType'],
    totalCount: response.data.totalCount,
    hasMore: response.data.hasMore,
  }
}

export async function getPersonalizedRecommendations(
  params: RecommendationParams = {}
): Promise<RecommendationListResponse> {
  const queryParams = new URLSearchParams()

  if (params.lat !== undefined) queryParams.set('lat', params.lat.toString())
  if (params.lng !== undefined) queryParams.set('lng', params.lng.toString())
  if (params.size !== undefined) queryParams.set('size', params.size.toString())

  const queryString = queryParams.toString()
  const endpoint = `/api/v1/recommendations${queryString ? `?${queryString}` : ''}`

  const response =
    await apiClient<ApiResponseWrapper<BackendRecommendationResponse>>(endpoint)
  return transformResponse(response)
}

export async function getPopularRecommendations(
  params: PopularRecommendationParams = {}
): Promise<RecommendationListResponse> {
  const queryParams = new URLSearchParams()

  if (params.size !== undefined) queryParams.set('size', params.size.toString())

  const queryString = queryParams.toString()
  const endpoint = `/api/v1/recommendations/popular${queryString ? `?${queryString}` : ''}`

  const response =
    await publicApiClient<ApiResponseWrapper<BackendRecommendationResponse>>(endpoint)
  return transformResponse(response)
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

  const endpoint = `/api/v1/recommendations/nearby?${queryParams.toString()}`

  const response =
    await publicApiClient<ApiResponseWrapper<BackendRecommendationResponse>>(endpoint)
  return transformResponse(response)
}
