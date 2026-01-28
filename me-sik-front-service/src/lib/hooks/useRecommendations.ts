'use client'

import { useQuery } from '@tanstack/react-query'
import { useSession } from 'next-auth/react'
import {
  getPersonalizedRecommendations,
  getPopularRecommendations,
  getNearbyRecommendations,
} from '@/lib/api/recommendation'
import type {
  RecommendationListResponse,
  RecommendationParams,
  PopularRecommendationParams,
  NearbyRecommendationParams,
} from '@/types/recommendation'

export const recommendationKeys = {
  all: ['recommendations'] as const,
  personalized: (params?: RecommendationParams) =>
    [...recommendationKeys.all, 'personalized', params] as const,
  popular: (params?: PopularRecommendationParams) =>
    [...recommendationKeys.all, 'popular', params] as const,
  nearby: (params: NearbyRecommendationParams) =>
    [...recommendationKeys.all, 'nearby', params] as const,
}

export function usePersonalizedRecommendations(params: RecommendationParams = {}) {
  return useQuery<RecommendationListResponse>({
    queryKey: recommendationKeys.personalized(params),
    queryFn: () => getPersonalizedRecommendations(params),
  })
}

export function usePopularRecommendations(params: PopularRecommendationParams = {}) {
  return useQuery<RecommendationListResponse>({
    queryKey: recommendationKeys.popular(params),
    queryFn: () => getPopularRecommendations(params),
    staleTime: 5 * 60 * 1000, // 5분간 캐시
  })
}

export function useNearbyRecommendations(params: NearbyRecommendationParams) {
  return useQuery<RecommendationListResponse>({
    queryKey: recommendationKeys.nearby(params),
    queryFn: () => getNearbyRecommendations(params),
    enabled: !!params.lat && !!params.lng,
  })
}

interface UseRecommendationsOptions {
  lat?: number
  lng?: number
  size?: number
}

export function useRecommendations(options: UseRecommendationsOptions = {}) {
  const { data: session, status } = useSession()
  const isAuthenticated = status === 'authenticated'
  const userName = session?.user?.name ?? undefined

  const personalizedQuery = useQuery<RecommendationListResponse>({
    queryKey: recommendationKeys.personalized(options),
    queryFn: () => getPersonalizedRecommendations(options),
    enabled: isAuthenticated,
  })

  const popularQuery = useQuery<RecommendationListResponse>({
    queryKey: recommendationKeys.popular({ size: options.size }),
    queryFn: () => getPopularRecommendations({ size: options.size }),
    enabled: !isAuthenticated,
  })

  const activeQuery = isAuthenticated ? personalizedQuery : popularQuery

  return {
    ...activeQuery,
    userName,
    isAuthenticated,
  }
}
