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
} from '@/lib/api/restaurant'
import type {
  SearchParams,
  PopularParams,
  RestaurantListResponse,
  CategoryResponse,
  MainCategoryResponse,
  Restaurant,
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
