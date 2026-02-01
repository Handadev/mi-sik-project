import { publicApiClient } from './client'
import type {
  Restaurant,
  RestaurantListResponse,
  CategoryResponse,
  MainCategoryResponse,
  SearchParams,
  PopularParams,
  PageInfo,
  MarkerListResponse,
  MarkerSearchParams,
} from '@/types/restaurant'

interface ApiResponseWrapper<T> {
  success: boolean
  data: T
}

interface BackendRestaurantListResponse {
  content: Restaurant[]
  page: PageInfo
}

function transformListResponse(
  response: ApiResponseWrapper<BackendRestaurantListResponse>
): RestaurantListResponse {
  return {
    restaurants: response.data.content,
    pageInfo: response.data.page,
  }
}

export async function searchRestaurants(
  params: SearchParams = {}
): Promise<RestaurantListResponse> {
  const queryParams = new URLSearchParams()

  if (params.q) queryParams.set('q', params.q)
  if (params.category) queryParams.set('category', params.category)
  if (params.mainCategory) queryParams.set('mainCategory', params.mainCategory)
  if (params.minRating !== undefined)
    queryParams.set('minRating', params.minRating.toString())
  if (params.sort) queryParams.set('sort', params.sort)
  if (params.page !== undefined) queryParams.set('page', params.page.toString())
  if (params.size !== undefined) queryParams.set('size', params.size.toString())

  const queryString = queryParams.toString()
  const endpoint = `/api/v1/restaurants/search${queryString ? `?${queryString}` : ''}`

  const response =
    await publicApiClient<ApiResponseWrapper<BackendRestaurantListResponse>>(
      endpoint
    )
  return transformListResponse(response)
}

export async function getCategories(): Promise<CategoryResponse> {
  const response =
    await publicApiClient<ApiResponseWrapper<CategoryResponse>>(
      '/api/v1/restaurants/categories'
    )
  return response.data
}

export async function getMainCategories(): Promise<MainCategoryResponse> {
  const response =
    await publicApiClient<ApiResponseWrapper<MainCategoryResponse>>(
      '/api/v1/restaurants/main-categories'
    )
  return response.data
}

export async function getPopularRestaurants(
  params: PopularParams = {}
): Promise<RestaurantListResponse> {
  const queryParams = new URLSearchParams()

  if (params.page !== undefined) queryParams.set('page', params.page.toString())
  if (params.size !== undefined) queryParams.set('size', params.size.toString())

  const queryString = queryParams.toString()
  const endpoint = `/api/v1/restaurants/popular${queryString ? `?${queryString}` : ''}`

  const response =
    await publicApiClient<ApiResponseWrapper<BackendRestaurantListResponse>>(
      endpoint
    )
  return transformListResponse(response)
}

export async function getRestaurantById(id: string): Promise<Restaurant> {
  const response = await publicApiClient<ApiResponseWrapper<Restaurant>>(
    `/api/v1/restaurants/${id}`
  )
  return response.data
}

export async function getNearbyRestaurants(params: {
  lat: number
  lng: number
  radius?: number
  category?: string
  minRating?: number
  sort?: 'distance' | 'rating'
  page?: number
  size?: number
}): Promise<RestaurantListResponse> {
  const queryParams = new URLSearchParams()

  queryParams.set('lat', params.lat.toString())
  queryParams.set('lng', params.lng.toString())
  if (params.radius !== undefined)
    queryParams.set('radius', params.radius.toString())
  if (params.category) queryParams.set('category', params.category)
  if (params.minRating !== undefined)
    queryParams.set('minRating', params.minRating.toString())
  if (params.sort) queryParams.set('sort', params.sort)
  if (params.page !== undefined) queryParams.set('page', params.page.toString())
  if (params.size !== undefined) queryParams.set('size', params.size.toString())

  const endpoint = `/api/v1/restaurants/nearby?${queryParams.toString()}`

  const response =
    await publicApiClient<ApiResponseWrapper<BackendRestaurantListResponse>>(
      endpoint
    )
  return transformListResponse(response)
}

/**
 * 지도 마커 데이터를 조회합니다.
 * H3 캐싱을 활용하여 대량의 마커를 효율적으로 조회합니다.
 */
export async function getMapMarkers(
  params: MarkerSearchParams
): Promise<MarkerListResponse> {
  const queryParams = new URLSearchParams()

  queryParams.set('lat', params.lat.toString())
  queryParams.set('lng', params.lng.toString())
  if (params.zoom !== undefined) {
    queryParams.set('zoom', params.zoom.toString())
  }

  const endpoint = `/api/v1/restaurants/markers?${queryParams.toString()}`

  const response = await publicApiClient<ApiResponseWrapper<MarkerListResponse>>(endpoint)
  return response.data
}
