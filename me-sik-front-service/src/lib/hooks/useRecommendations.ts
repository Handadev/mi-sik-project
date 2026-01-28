'use client'

import { useQuery } from '@tanstack/react-query'
import { useSession } from 'next-auth/react'
import {
  getPopularRecommendations,
  getNearbyRecommendations,
} from '@/lib/api/recommendation'
import type {
  RecommendationListResponse,
  PopularRecommendationParams,
  NearbyRecommendationParams,
} from '@/types/recommendation'

export const recommendationKeys = {
  all: ['recommendations'] as const,
  popular: (params?: PopularRecommendationParams) =>
    [...recommendationKeys.all, 'popular', params] as const,
  nearby: (params: NearbyRecommendationParams) =>
    [...recommendationKeys.all, 'nearby', params] as const,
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
  size?: number
}

export function useRecommendations(options: UseRecommendationsOptions = {}) {
  const { data: session, status } = useSession()
  const isAuthenticated = status === 'authenticated'
  const userName = session?.user?.name ?? undefined

  // 현재는 로그인 여부와 관계없이 인기 맛집 표시
  // TODO: 개인화 추천 API 구현 후 로그인 사용자에게 개인화 추천 제공
  const query = useQuery<RecommendationListResponse>({
    queryKey: recommendationKeys.popular({ size: options.size }),
    queryFn: () => getPopularRecommendations({ size: options.size }),
    staleTime: 5 * 60 * 1000,
  })

  return {
    ...query,
    userName,
    isAuthenticated,
  }
}
