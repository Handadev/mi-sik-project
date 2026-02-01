'use client'

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  getReviewsByRestaurantId,
  getReviewById,
  createReview,
  getAverageRating,
  getReviewCount,
  type ReviewListResponse,
} from '@/lib/api/review'
import type { Review, ReviewFormData } from '@/types/review'

export const reviewKeys = {
  all: ['reviews'] as const,
  restaurant: (restaurantId: string) =>
    [...reviewKeys.all, 'restaurant', restaurantId] as const,
  detail: (reviewId: number) => [...reviewKeys.all, 'detail', reviewId] as const,
  rating: (restaurantId: string) =>
    [...reviewKeys.all, 'rating', restaurantId] as const,
  count: (restaurantId: string) =>
    [...reviewKeys.all, 'count', restaurantId] as const,
}

interface UseRestaurantReviewsParams {
  cursorId?: number
  size?: number
}

export function useRestaurantReviews(
  restaurantId: string,
  params: UseRestaurantReviewsParams = {}
) {
  return useQuery<ReviewListResponse>({
    queryKey: [...reviewKeys.restaurant(restaurantId), params],
    queryFn: () => getReviewsByRestaurantId(restaurantId, params),
    enabled: !!restaurantId,
  })
}

export function useReviewDetail(reviewId: number) {
  return useQuery<Review>({
    queryKey: reviewKeys.detail(reviewId),
    queryFn: () => getReviewById(reviewId),
    enabled: !!reviewId,
  })
}

export function useCreateReview() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (data: ReviewFormData & { restaurantId: string }) =>
      createReview(data),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({
        queryKey: reviewKeys.restaurant(variables.restaurantId),
      })
      queryClient.invalidateQueries({
        queryKey: reviewKeys.rating(variables.restaurantId),
      })
      queryClient.invalidateQueries({
        queryKey: reviewKeys.count(variables.restaurantId),
      })
    },
  })
}

export function useAverageRating(restaurantId: string) {
  return useQuery<number>({
    queryKey: reviewKeys.rating(restaurantId),
    queryFn: () => getAverageRating(restaurantId),
    enabled: !!restaurantId,
    staleTime: 60 * 1000,
  })
}

export function useReviewCount(restaurantId: string) {
  return useQuery<number>({
    queryKey: reviewKeys.count(restaurantId),
    queryFn: () => getReviewCount(restaurantId),
    enabled: !!restaurantId,
    staleTime: 60 * 1000,
  })
}
