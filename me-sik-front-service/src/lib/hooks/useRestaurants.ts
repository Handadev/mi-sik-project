'use client'

import { useCallback } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import {
  searchRestaurants,
  getCategories,
  getMainCategories,
  getPopularRestaurants,
  getNearbyRestaurants,
  getRestaurantById,
  getMapMarkers,
} from '@/lib/api/restaurant'
import type {
  SearchParams,
  PopularParams,
  RestaurantListResponse,
  CategoryResponse,
  MainCategoryResponse,
  Restaurant,
  MarkerListResponse,
  MarkerSearchParams,
} from '@/types/restaurant'

export const restaurantKeys = {
  all: ['restaurants'] as const,
  lists: () => [...restaurantKeys.all, 'list'] as const,
  list: (filters: SearchParams) =>
    [...restaurantKeys.lists(), filters] as const,
  details: () => [...restaurantKeys.all, 'detail'] as const,
  detail: (id: string) => [...restaurantKeys.details(), id] as const,
  popular: (params?: PopularParams) =>
    [...restaurantKeys.all, 'popular', params] as const,
  nearby: (params: {
    lat: number
    lng: number
    radius?: number
    category?: string
    minRating?: number
    sort?: 'distance' | 'rating'
    page?: number
    size?: number
  }) => [...restaurantKeys.all, 'nearby', params] as const,
  markers: (params: MarkerSearchParams) =>
    [...restaurantKeys.all, 'markers', params] as const,
  categories: () => [...restaurantKeys.all, 'categories'] as const,
  mainCategories: () => [...restaurantKeys.all, 'mainCategories'] as const,
}

export function useSearchRestaurants(params: SearchParams = {}) {
  return useQuery<RestaurantListResponse>({
    queryKey: restaurantKeys.list(params),
    queryFn: () => searchRestaurants(params),
  })
}

export function useCategories() {
  return useQuery<CategoryResponse>({
    queryKey: restaurantKeys.categories(),
    queryFn: getCategories,
    staleTime: 5 * 60 * 1000, // 5분간 캐시
  })
}

export function useMainCategories() {
  return useQuery<MainCategoryResponse>({
    queryKey: restaurantKeys.mainCategories(),
    queryFn: getMainCategories,
    staleTime: 10 * 60 * 1000, // 10분간 캐시 (대분류는 거의 변경되지 않음)
  })
}

export function usePopularRestaurants(params: PopularParams = {}) {
  return useQuery<RestaurantListResponse>({
    queryKey: restaurantKeys.popular(params),
    queryFn: () => getPopularRestaurants(params),
  })
}

export function useRestaurantDetail(id: string) {
  return useQuery<Restaurant>({
    queryKey: restaurantKeys.detail(id),
    queryFn: () => getRestaurantById(id),
    enabled: !!id,
  })
}

export function useNearbyRestaurants(params: {
  lat: number
  lng: number
  radius?: number
  category?: string
  minRating?: number
  sort?: 'distance' | 'rating'
  page?: number
  size?: number
}) {
  return useQuery<RestaurantListResponse>({
    queryKey: restaurantKeys.nearby(params),
    queryFn: () => getNearbyRestaurants(params),
    enabled: !!params.lat && !!params.lng,
  })
}

/**
 * 지도 마커 데이터를 조회하는 훅.
 * 줌 레벨에 따라 H3 캐시를 활용하여 효율적으로 마커를 조회합니다.
 *
 * @param params 위치 및 줌 레벨 파라미터
 * @param options 추가 옵션
 * @returns 마커 목록 쿼리 결과
 */
export function useMapMarkers(
  params: MarkerSearchParams,
  options?: { enabled?: boolean }
) {
  return useQuery<MarkerListResponse>({
    queryKey: restaurantKeys.markers(params),
    queryFn: () => getMapMarkers(params),
    enabled: options?.enabled !== false && !!params.lat && !!params.lng,
    staleTime: 30 * 1000, // 30초간 캐시 (지도 이동이 빈번하므로 짧게)
  })
}

export function usePrefetchRestaurantDetail() {
  let queryClient: ReturnType<typeof useQueryClient> | null = null

  try {
    // eslint-disable-next-line react-hooks/rules-of-hooks
    queryClient = useQueryClient()
  } catch {
    // QueryClientProvider 외부에서 호출된 경우 (테스트 환경 등)
  }

  const prefetch = useCallback(
    (id: string) => {
      if (!queryClient) return

      queryClient.prefetchQuery({
        queryKey: restaurantKeys.detail(id),
        queryFn: () => getRestaurantById(id),
        staleTime: 5 * 60 * 1000, // 5분
      })
    },
    [queryClient]
  )

  return prefetch
}
