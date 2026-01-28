import { apiClient } from './client'
import type {
  RestaurantListResponse,
  RestaurantDetail,
  RestaurantStatusChangeRequest,
} from '@/types/restaurant'

interface ApiResponse<T> {
  success: boolean
  data: T
  message?: string
}

export interface GetRestaurantsParams {
  page?: number
  size?: number
  status?: string
  search?: string
  category?: string
}

export async function getRestaurants(
  params: GetRestaurantsParams = {},
  accessToken: string
): Promise<ApiResponse<RestaurantListResponse>> {
  const searchParams = new URLSearchParams()
  if (params.page !== undefined) searchParams.set('page', String(params.page))
  if (params.size !== undefined) searchParams.set('size', String(params.size))
  if (params.status) searchParams.set('status', params.status)
  if (params.search) searchParams.set('search', params.search)
  if (params.category) searchParams.set('category', params.category)

  const query = searchParams.toString()
  const endpoint = `/api/v1/admin/restaurants${query ? `?${query}` : ''}`

  return apiClient<ApiResponse<RestaurantListResponse>>(endpoint, { method: 'GET' }, accessToken)
}

export async function getRestaurantById(
  restaurantId: string,
  accessToken: string
): Promise<ApiResponse<RestaurantDetail>> {
  return apiClient<ApiResponse<RestaurantDetail>>(
    `/api/v1/admin/restaurants/${restaurantId}`,
    { method: 'GET' },
    accessToken
  )
}

export async function updateRestaurantStatus(
  restaurantId: string,
  data: RestaurantStatusChangeRequest,
  accessToken: string
): Promise<ApiResponse<RestaurantDetail>> {
  return apiClient<ApiResponse<RestaurantDetail>>(
    `/api/v1/admin/restaurants/${restaurantId}/status`,
    { method: 'PUT', body: data },
    accessToken
  )
}
